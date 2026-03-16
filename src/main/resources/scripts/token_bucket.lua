-- Token Bucket rate limiter (atomic refill + consume)
-- KEYS[1]: Redis key (hash storing tokens, last_refill)
-- ARGV[1]: current time (epoch seconds)
-- ARGV[2]: bucket capacity (max tokens)
-- ARGV[3]: refill rate (tokens per second)
-- ARGV[4]: TTL seconds for key expiry (idle cleanup)
-- Returns: { allowed (0/1), remaining_tokens (int), reset_epoch_seconds }

local key = KEYS[1]
local now = tonumber(ARGV[1])
local capacity = tonumber(ARGV[2])
local refill_rate = tonumber(ARGV[3])
local ttl = tonumber(ARGV[4])

local tokens_str = redis.call('HGET', key, 'tokens')
local last_refill_str = redis.call('HGET', key, 'last_refill')

local tokens
local last_refill

if tokens_str == false or tokens_str == nil or last_refill_str == false or last_refill_str == nil then
  -- First use: start with full bucket
  tokens = capacity
  last_refill = now
else
  tokens = tonumber(tokens_str)
  last_refill = tonumber(last_refill_str)
  -- Refill: tokens += (now - last_refill) * refill_rate, cap at capacity
  local elapsed = now - last_refill
  if elapsed > 0 and refill_rate > 0 then
    tokens = math.min(capacity, tokens + elapsed * refill_rate)
  end
  last_refill = now
end

local allowed = 0
if tokens >= 1 then
  tokens = tokens - 1
  allowed = 1
end

local remaining = math.floor(tokens)

-- Reset time: when bucket will be full again (for client retry-after semantics)
local reset_epoch = now
if refill_rate > 0 and tokens < capacity then
  local seconds_until_full = (capacity - tokens) / refill_rate
  reset_epoch = now + math.ceil(seconds_until_full)
end

redis.call('HSET', key, 'tokens', tostring(tokens), 'last_refill', tostring(last_refill))
redis.call('EXPIRE', key, ttl)

return { allowed, remaining, reset_epoch }

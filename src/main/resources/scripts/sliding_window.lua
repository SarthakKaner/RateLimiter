local key = KEYS[1]
local limit = tonumber(ARGV[1])
local window = tonumber(ARGV[2])
local now = tonumber(ARGV[3])
local window_start = now - window

redis.call('ZREMRANGEBYSCORE', key, 0, window_start)
local current = redis.call('ZCARD', key)

if current >= limit then
    return 0
end

redis.call('ZADD', key, now, now .. "-" .. math.random())
redis.call('EXPIRE', key, window)

return 1
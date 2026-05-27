-- server/src/main/resources/scripts/deduct-stock.lua

-- KEYS[1] = Product Stock Key (e.g., "flashsale:stock:1001")
-- ARGV[1] = Quantity to deduct (e.g., "1")

local stockKey = KEYS[1]
local amountToDeduct = tonumber(ARGV[1])

local currentStock = tonumber(redis.call('get', stockKey))

-- If the key doesn't exist, the product isn't loaded in the cache
if not currentStock then
    return -1 
end

-- Check if we have enough stock to fulfill the request
if currentStock >= amountToDeduct then
    -- Atomically decrement
    redis.call('decrby', stockKey, amountToDeduct)
    -- Success: returns remaining stock
    return currentStock - amountToDeduct 
else
    -- Failure: Insufficient stock
    return -2 
end
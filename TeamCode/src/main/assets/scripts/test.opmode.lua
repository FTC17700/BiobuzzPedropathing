---@type LuaDcMotor
local motor
---@type LuaServo
local servo

function init()
    motor = hardware:getDeviceMap("dcmotor"):getDcMotor("motor")
    servo = hardware:getDeviceMap("servo"):getServo("servo")
end

function loop(dt)
    motor:setPower(0.8)
    servo:setPosition(math.sin(util:getTime()))
end

function stop()
    motor:setPower(0)
    servo:setPosition(0.5)
end
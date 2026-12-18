---@type LuaDcMotor
local motor

function init()
    motor = hardware:getMotor("leftFront")
    motor:setReversed(true)
end

function loop(dt)
    motor:setPower(0.8)
end

function stop()
    motor:setPower(0)
end
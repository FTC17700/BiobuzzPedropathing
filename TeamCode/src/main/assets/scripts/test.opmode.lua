---@type LuaDcMotor
local motor

function init()
    motor = hardware:getDeviceMap("dcmotor"):getDcMotor("motor")
end

function loop()
    motor:setPower(0.8)
end

function stop()
    motor:setPower(0)
end
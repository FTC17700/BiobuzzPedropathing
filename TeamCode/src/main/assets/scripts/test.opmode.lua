---@type LuaDcMotor
local motor

function init()
    print(hardware)
    print(hardware:getDeviceMap("dcmotor"))
    print(hardware:getDeviceMap("dcmotor"):getDevice("leftFront"))
end

function loop(dt)
    motor:setPower(0.8)
end

function stop()
    motor:setPower(0)
end
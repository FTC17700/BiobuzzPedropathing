---@type LuaDcMotor
local motor
---@type LuaServo
local servo
---@type LuaFollower
local follower

function init()
    motor = hardware:getDeviceMap("dcmotor"):getDcMotor("motor")
    servo = hardware:getDeviceMap("servo"):getServo("servo")

    follower = hardware:getOrCreateFollower(
        config:loadConfig("configs/biobuzz_drivetrain.json", "mecanum_drivetrain"),
        config:loadConfig("configs/biobuzz_pinpoint.json", "pinpoint_localizer"),
        "biobuzz"
    )
end

function loop(dt)
    motor:setPower(0.8)
    servo:setPosition(math.sin(util:getTime()))
end

function stop()
    motor:setPower(0)
    servo:setPosition(0.5)
end
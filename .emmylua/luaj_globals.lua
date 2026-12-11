---@meta
-- Auto-generated LuaJ globals for EmmyLua2

---@class com.github.lordzintick.scripting.lua.HardwareAPI
---@alias HardwareAPI com.github.lordzintick.scripting.lua.HardwareAPI
local _com_github_lordzintick_scripting_lua_HardwareAPI = {}
function _com_github_lordzintick_scripting_lua_HardwareAPI:init() end
---@param drivetrainConfig com.github.lordzintick.scripting.config.hardware.MecanumDrivetrainConfig
---@param localizerConfig com.github.lordzintick.scripting.config.hardware.PinpointLocalizerConfig
---@param foresightConfigName string
---@return com.github.lordzintick.scripting.lua.pedro.LuaFollower
function _com_github_lordzintick_scripting_lua_HardwareAPI:getOrCreateFollower(drivetrainConfig, localizerConfig, foresightConfigName) end
---@param name string
---@param typeName string
---@return com.github.lordzintick.scripting.lua.devices.LuaDevice
function _com_github_lordzintick_scripting_lua_HardwareAPI:getDevice(name, typeName) end
---@param config com.github.lordzintick.scripting.config.hardware.MecanumDrivetrainConfig
---@return com.github.lordzintick.scripting.lua.wrapper.LuaMecanumDrivetrain
function _com_github_lordzintick_scripting_lua_HardwareAPI:createMecanumDrivetrain(config) end
---@return com.github.lordzintick.scripting.lua.wrapper.LuaTelemetry
function _com_github_lordzintick_scripting_lua_HardwareAPI:getTelemetry() end
---@param name string
---@return com.github.lordzintick.scripting.lua.devices.LuaServo
function _com_github_lordzintick_scripting_lua_HardwareAPI:getServo(name) end
---@param name string
---@return com.github.lordzintick.scripting.lua.devices.LuaDcMotor
function _com_github_lordzintick_scripting_lua_HardwareAPI:getMotor(name) end
function _com_github_lordzintick_scripting_lua_HardwareAPI:start() end
function _com_github_lordzintick_scripting_lua_HardwareAPI:stop() end

---@class com.github.lordzintick.scripting.config.hardware.MecanumDrivetrainConfig
---@alias MecanumDrivetrainConfig com.github.lordzintick.scripting.config.hardware.MecanumDrivetrainConfig
---@field CODEC any
local _com_github_lordzintick_scripting_config_hardware_MecanumDrivetrainConfig = {}

---@class com.github.lordzintick.scripting.config.hardware.PinpointLocalizerConfig
---@alias PinpointLocalizerConfig com.github.lordzintick.scripting.config.hardware.PinpointLocalizerConfig
---@field CODEC any
local _com_github_lordzintick_scripting_config_hardware_PinpointLocalizerConfig = {}

---@class com.github.lordzintick.scripting.lua.pedro.LuaFollower
---@alias LuaFollower com.github.lordzintick.scripting.lua.pedro.LuaFollower
local _com_github_lordzintick_scripting_lua_pedro_LuaFollower = {}
function _com_github_lordzintick_scripting_lua_pedro_LuaFollower:update() end
---@param pose com.github.lordzintick.scripting.lua.pedro.LuaPose
function _com_github_lordzintick_scripting_lua_pedro_LuaFollower:setPose(pose) end
function _com_github_lordzintick_scripting_lua_pedro_LuaFollower:resetPose() end
---@param gamepad com.github.lordzintick.scripting.lua.wrapper.LuaGamepad
function _com_github_lordzintick_scripting_lua_pedro_LuaFollower:globalDrive(gamepad) end

---@class com.github.lordzintick.scripting.lua.pedro.LuaPose
---@alias LuaPose com.github.lordzintick.scripting.lua.pedro.LuaPose
local _com_github_lordzintick_scripting_lua_pedro_LuaPose = {}
---@return number
function _com_github_lordzintick_scripting_lua_pedro_LuaPose:x() end
---@return number
function _com_github_lordzintick_scripting_lua_pedro_LuaPose:y() end
---@return number
function _com_github_lordzintick_scripting_lua_pedro_LuaPose:heading() end

---@class com.github.lordzintick.scripting.lua.wrapper.LuaGamepad
---@alias LuaGamepad com.github.lordzintick.scripting.lua.wrapper.LuaGamepad
local _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad = {}
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:b() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:x() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:a() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rb() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:start() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:y() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:lt() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:back() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rt() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:lb() end
---@return any
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:getDefaultDrivePowers() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadLeft() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadRight() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadDown() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadUp() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:aPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:bPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:xPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:yPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadLeftPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadRightPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadDownPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:dpadUpPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:lbPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rbPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:ltPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rtPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:startPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:backPressed() end
---@return number
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rightStickY() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:leftStickButton() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rightStickButton() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:leftStickButtonPressed() end
---@return boolean
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rightStickButtonPressed() end
---@return number
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:leftStickY() end
---@return number
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:leftStickX() end
---@return number
function _com_github_lordzintick_scripting_lua_wrapper_LuaGamepad:rightStickX() end

---@class com.github.lordzintick.scripting.lua.devices.LuaDevice
---@alias LuaDevice com.github.lordzintick.scripting.lua.devices.LuaDevice
local _com_github_lordzintick_scripting_lua_devices_LuaDevice = {}

---@class com.github.lordzintick.scripting.lua.wrapper.LuaMecanumDrivetrain
---@alias LuaMecanumDrivetrain com.github.lordzintick.scripting.lua.wrapper.LuaMecanumDrivetrain
local _com_github_lordzintick_scripting_lua_wrapper_LuaMecanumDrivetrain = {}
---@param gamepad com.github.lordzintick.scripting.lua.wrapper.LuaGamepad
function _com_github_lordzintick_scripting_lua_wrapper_LuaMecanumDrivetrain:drive(gamepad) end

---@class com.github.lordzintick.scripting.lua.wrapper.LuaTelemetry
---@alias LuaTelemetry com.github.lordzintick.scripting.lua.wrapper.LuaTelemetry
local _com_github_lordzintick_scripting_lua_wrapper_LuaTelemetry = {}
function _com_github_lordzintick_scripting_lua_wrapper_LuaTelemetry:update() end
---@param caption string
---@param data string
function _com_github_lordzintick_scripting_lua_wrapper_LuaTelemetry:addData(caption, data) end

---@class com.github.lordzintick.scripting.lua.devices.LuaServo
---@alias LuaServo com.github.lordzintick.scripting.lua.devices.LuaServo
local _com_github_lordzintick_scripting_lua_devices_LuaServo = {}
---@param pos number
function _com_github_lordzintick_scripting_lua_devices_LuaServo:setPosition(pos) end

---@class com.github.lordzintick.scripting.lua.devices.LuaDcMotor
---@alias LuaDcMotor com.github.lordzintick.scripting.lua.devices.LuaDcMotor
local _com_github_lordzintick_scripting_lua_devices_LuaDcMotor = {}
function _com_github_lordzintick_scripting_lua_devices_LuaDcMotor:stop() end
---@param power number
function _com_github_lordzintick_scripting_lua_devices_LuaDcMotor:setPower(power) end
---@param mode string
function _com_github_lordzintick_scripting_lua_devices_LuaDcMotor:setMode(mode) end
---@param reversed boolean
function _com_github_lordzintick_scripting_lua_devices_LuaDcMotor:setReversed(reversed) end
---@param behaviour string
function _com_github_lordzintick_scripting_lua_devices_LuaDcMotor:setZeroPowerBehaviour(behaviour) end

---@class com.github.lordzintick.scripting.config.ConfigAPI
---@alias ConfigAPI com.github.lordzintick.scripting.config.ConfigAPI
local _com_github_lordzintick_scripting_config_ConfigAPI = {}
---@param path string
---@param typeName string
---@return com.github.lordzintick.scripting.config.IConfig
function _com_github_lordzintick_scripting_config_ConfigAPI:loadConfig(path, typeName) end
function _com_github_lordzintick_scripting_config_ConfigAPI:init() end
function _com_github_lordzintick_scripting_config_ConfigAPI:start() end
function _com_github_lordzintick_scripting_config_ConfigAPI:stop() end

---@class com.github.lordzintick.scripting.config.IConfig
---@alias IConfig com.github.lordzintick.scripting.config.IConfig
local _com_github_lordzintick_scripting_config_IConfig = {}

---@class com.github.lordzintick.scripting.lua.InputAPI
---@alias InputAPI com.github.lordzintick.scripting.lua.InputAPI
---@field gamepad1 com.github.lordzintick.scripting.lua.wrapper.LuaGamepad
---@field gamepad2 com.github.lordzintick.scripting.lua.wrapper.LuaGamepad
local _com_github_lordzintick_scripting_lua_InputAPI = {}
function _com_github_lordzintick_scripting_lua_InputAPI:init() end
function _com_github_lordzintick_scripting_lua_InputAPI:start() end
function _com_github_lordzintick_scripting_lua_InputAPI:stop() end

---@class com.github.lordzintick.scripting.lua.SoftwareAPI
---@alias SoftwareAPI com.github.lordzintick.scripting.lua.SoftwareAPI
local _com_github_lordzintick_scripting_lua_SoftwareAPI = {}
---@param path string
---@return any
function _com_github_lordzintick_scripting_lua_SoftwareAPI:require(path) end
---@param prop string
---@param fallback any
---@return any
function _com_github_lordzintick_scripting_lua_SoftwareAPI:getPropOr(prop, fallback) end
---@param prop string
---@return any
function _com_github_lordzintick_scripting_lua_SoftwareAPI:getProp(prop) end
---@param prop string
---@param value any
---@return any
function _com_github_lordzintick_scripting_lua_SoftwareAPI:setProp(prop, value) end
---@param x number
---@param y number
---@param headingDeg number
---@return com.github.lordzintick.scripting.lua.pedro.LuaPose
function _com_github_lordzintick_scripting_lua_SoftwareAPI:getPose(x, y, headingDeg) end
function _com_github_lordzintick_scripting_lua_SoftwareAPI:init() end
function _com_github_lordzintick_scripting_lua_SoftwareAPI:start() end
function _com_github_lordzintick_scripting_lua_SoftwareAPI:stop() end

---@class com.github.lordzintick.scripting.lua.UtilAPI
---@alias UtilAPI com.github.lordzintick.scripting.lua.UtilAPI
local _com_github_lordzintick_scripting_lua_UtilAPI = {}
---@return number
function _com_github_lordzintick_scripting_lua_UtilAPI:getTime() end
function _com_github_lordzintick_scripting_lua_UtilAPI:init() end
function _com_github_lordzintick_scripting_lua_UtilAPI:start() end
function _com_github_lordzintick_scripting_lua_UtilAPI:stop() end


---@type com.github.lordzintick.scripting.lua.HardwareAPI
hardware = nil
---@type com.github.lordzintick.scripting.config.ConfigAPI
config = nil
---@type com.github.lordzintick.scripting.lua.InputAPI
input = nil
---@type com.github.lordzintick.scripting.lua.SoftwareAPI
software = nil
---@type com.github.lordzintick.scripting.lua.UtilAPI
util = nil

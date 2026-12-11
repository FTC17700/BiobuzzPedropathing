---@meta
-- Auto-generated LuaJ globals for EmmyLua2

---@class com.github.lordzintick.api.lua.HardwareAPI
---@alias HardwareAPI com.github.lordzintick.api.lua.HardwareAPI
---@field telemetry com.github.lordzintick.api.lua.wrapper.LuaTelemetry
local _com_github_lordzintick_api_lua_HardwareAPI = {}
---@param type string
---@return com.github.lordzintick.api.lua.devices.LuaDeviceMapping
function _com_github_lordzintick_api_lua_HardwareAPI:getDeviceMap(type) end

---@class com.github.lordzintick.api.lua.wrapper.LuaTelemetry
---@alias LuaTelemetry com.github.lordzintick.api.lua.wrapper.LuaTelemetry
local _com_github_lordzintick_api_lua_wrapper_LuaTelemetry = {}
function _com_github_lordzintick_api_lua_wrapper_LuaTelemetry:update() end
---@param caption string
---@param data string
function _com_github_lordzintick_api_lua_wrapper_LuaTelemetry:addData(caption, data) end

---@class com.github.lordzintick.api.lua.devices.LuaDeviceMapping
---@alias LuaDeviceMapping com.github.lordzintick.api.lua.devices.LuaDeviceMapping
local _com_github_lordzintick_api_lua_devices_LuaDeviceMapping = {}
---@param key string
---@return com.github.lordzintick.api.lua.devices.LuaDevice
function _com_github_lordzintick_api_lua_devices_LuaDeviceMapping:getDevice(key) end
---@param key string
---@return com.github.lordzintick.api.lua.devices.LuaDcMotor
function _com_github_lordzintick_api_lua_devices_LuaDeviceMapping:getDcMotor(key) end
---@param key string
---@return com.github.lordzintick.api.lua.devices.LuaServo
function _com_github_lordzintick_api_lua_devices_LuaDeviceMapping:getServo(key) end

---@class com.github.lordzintick.api.lua.devices.LuaDevice
---@alias LuaDevice com.github.lordzintick.api.lua.devices.LuaDevice
local _com_github_lordzintick_api_lua_devices_LuaDevice = {}

---@class com.github.lordzintick.api.lua.devices.LuaDcMotor
---@alias LuaDcMotor com.github.lordzintick.api.lua.devices.LuaDcMotor
local _com_github_lordzintick_api_lua_devices_LuaDcMotor = {}
---@param power number
function _com_github_lordzintick_api_lua_devices_LuaDcMotor:setPower(power) end

---@class com.github.lordzintick.api.lua.devices.LuaServo
---@alias LuaServo com.github.lordzintick.api.lua.devices.LuaServo
local _com_github_lordzintick_api_lua_devices_LuaServo = {}
---@param pos number
function _com_github_lordzintick_api_lua_devices_LuaServo:setPosition(pos) end

---@class com.github.lordzintick.api.lua.InputAPI
---@alias InputAPI com.github.lordzintick.api.lua.InputAPI
---@field gamepad1 com.github.lordzintick.api.lua.wrapper.LuaGamepad
---@field gamepad2 com.github.lordzintick.api.lua.wrapper.LuaGamepad
local _com_github_lordzintick_api_lua_InputAPI = {}

---@class com.github.lordzintick.api.lua.wrapper.LuaGamepad
---@alias LuaGamepad com.github.lordzintick.api.lua.wrapper.LuaGamepad
local _com_github_lordzintick_api_lua_wrapper_LuaGamepad = {}
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:b() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:x() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:a() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rb() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:start() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:y() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:lt() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:back() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rt() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:lb() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadLeft() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadRight() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadDown() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadUp() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:aPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:bPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:xPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:yPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadLeftPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadRightPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadDownPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadUpPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:lbPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rbPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:ltPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rtPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:startPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:backPressed() end
---@return number
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:leftStickX() end
---@return number
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:leftStickY() end
---@return number
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rightStickX() end
---@return number
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rightStickY() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:leftStickButton() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rightStickButton() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:leftStickButtonPressed() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rightStickButtonPressed() end

---@class com.github.lordzintick.api.lua.SoftwareAPI
---@alias SoftwareAPI com.github.lordzintick.api.lua.SoftwareAPI
local _com_github_lordzintick_api_lua_SoftwareAPI = {}
---@param path string
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:require(path) end
---@param prop string
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:getProp(prop) end
---@param prop string
---@param value any
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:setProp(prop, value) end
---@param prop string
---@param fallback any
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:getPropOr(prop, fallback) end

---@class com.github.lordzintick.api.lua.UtilAPI
---@alias UtilAPI com.github.lordzintick.api.lua.UtilAPI
local _com_github_lordzintick_api_lua_UtilAPI = {}
---@return number
function _com_github_lordzintick_api_lua_UtilAPI:getTime() end


---@type com.github.lordzintick.api.lua.HardwareAPI
hardware = nil
---@type com.github.lordzintick.api.lua.InputAPI
input = nil
---@type com.github.lordzintick.api.lua.SoftwareAPI
software = nil
---@type com.github.lordzintick.api.lua.UtilAPI
util = nil

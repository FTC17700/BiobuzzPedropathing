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
---@param caption string
---@param data string
function _com_github_lordzintick_api_lua_wrapper_LuaTelemetry:addData(caption, data) end
function _com_github_lordzintick_api_lua_wrapper_LuaTelemetry:update() end

---@class com.github.lordzintick.api.lua.devices.LuaDeviceMapping
---@alias LuaDeviceMapping com.github.lordzintick.api.lua.devices.LuaDeviceMapping
local _com_github_lordzintick_api_lua_devices_LuaDeviceMapping = {}
---@param key string
---@return com.github.lordzintick.api.lua.devices.LuaDcMotor
function _com_github_lordzintick_api_lua_devices_LuaDeviceMapping:getDcMotor(key) end
---@param key string
---@return com.github.lordzintick.api.lua.devices.LuaDevice
function _com_github_lordzintick_api_lua_devices_LuaDeviceMapping:getDevice(key) end

---@class com.github.lordzintick.api.lua.devices.LuaDcMotor
---@alias LuaDcMotor com.github.lordzintick.api.lua.devices.LuaDcMotor
local _com_github_lordzintick_api_lua_devices_LuaDcMotor = {}
---@param power number
function _com_github_lordzintick_api_lua_devices_LuaDcMotor:setPower(power) end

---@class com.github.lordzintick.api.lua.devices.LuaDevice
---@alias LuaDevice com.github.lordzintick.api.lua.devices.LuaDevice
local _com_github_lordzintick_api_lua_devices_LuaDevice = {}

---@class com.github.lordzintick.api.lua.InputAPI
---@alias InputAPI com.github.lordzintick.api.lua.InputAPI
---@field gamepad1 com.github.lordzintick.api.lua.wrapper.LuaGamepad
---@field gamepad2 com.github.lordzintick.api.lua.wrapper.LuaGamepad
local _com_github_lordzintick_api_lua_InputAPI = {}

---@class com.github.lordzintick.api.lua.wrapper.LuaGamepad
---@alias LuaGamepad com.github.lordzintick.api.lua.wrapper.LuaGamepad
local _com_github_lordzintick_api_lua_wrapper_LuaGamepad = {}
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rt() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:lb() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadRight() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadLeft() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadUp() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:dpadDown() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:y() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:b() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:x() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:a() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:rb() end
---@return boolean
function _com_github_lordzintick_api_lua_wrapper_LuaGamepad:lt() end

---@class com.github.lordzintick.api.lua.SoftwareAPI
---@alias SoftwareAPI com.github.lordzintick.api.lua.SoftwareAPI
local _com_github_lordzintick_api_lua_SoftwareAPI = {}
---@param path string
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:require(path) end
---@param prop string
---@param value any
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:setProp(prop, value) end
---@param prop string
---@param fallback any
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:getPropOr(prop, fallback) end
---@param prop string
---@return any
function _com_github_lordzintick_api_lua_SoftwareAPI:getProp(prop) end


---@type com.github.lordzintick.api.lua.HardwareAPI
hardware = nil
---@type com.github.lordzintick.api.lua.InputAPI
input = nil
---@type com.github.lordzintick.api.lua.SoftwareAPI
software = nil

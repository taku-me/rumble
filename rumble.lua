-- rumble: TR-808/909 hybrid drum synth
-- MIDI drum module with analog-modeled synthesis
--
-- E1: select voice
-- E2: select param
-- E3: adjust value
-- K2/K3: prev/next voice
-- K1+K3: preview trigger

engine.name = "Rumble"

local voices = {}
local current_voice = 1
local current_param = 1
local k1_held = false
local flash_voice = 0
local flash_counter = 0

-- midi note -> voice index
local note_map = {
  [36] = 1,   -- kick
  [38] = 2,   -- snare
  [39] = 3,   -- clap
  [42] = 4,   -- closed hh
  [46] = 5,   -- open hh
  [43] = 6,   -- tom lo
  [47] = 7,   -- tom mid
  [50] = 8,   -- tom hi
  [49] = 9,   -- cymbal
  [37] = 10,  -- rimshot
  [56] = 11,  -- cowbell
}

local function define_voices()
  voices = {
    { name = "KICK",    note = 36, cmd = "kick",
      params = {
        { id = "kick_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "kick_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "kick_decay", name = "decay", min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "kick_tone",  name = "tone",  min = 0, max = 1, default = 0.5, fmt = "%.2f" },
        { id = "kick_click", name = "click", min = 0, max = 1, default = 0.5, fmt = "%.2f" },
      }},
    { name = "SNARE",   note = 38, cmd = "snare",
      params = {
        { id = "snare_amp",    name = "amp",    min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "snare_tune",   name = "tune",   min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "snare_decay",  name = "decay",  min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "snare_tone",   name = "tone",   min = 0, max = 1, default = 0.5, fmt = "%.2f" },
        { id = "snare_snappy", name = "snappy", min = 0, max = 1, default = 0.5, fmt = "%.2f" },
      }},
    { name = "CLAP",    note = 39, cmd = "clap",
      params = {
        { id = "clap_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "clap_decay", name = "decay", min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "clap_tone",  name = "tone",  min = 0, max = 1, default = 0.5, fmt = "%.2f" },
      }},
    { name = "C.HH",    note = 42, cmd = "chh",
      params = {
        { id = "chh_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "chh_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "chh_decay", name = "decay", min = 0, max = 1, default = 0.5, fmt = "%.2f" },
        { id = "chh_tone",  name = "tone",  min = 0, max = 1, default = 0.5, fmt = "%.2f" },
      }},
    { name = "O.HH",    note = 46, cmd = "ohh",
      params = {
        { id = "ohh_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "ohh_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "ohh_decay", name = "decay", min = 0, max = 1, default = 0.5, fmt = "%.2f" },
        { id = "ohh_tone",  name = "tone",  min = 0, max = 1, default = 0.5, fmt = "%.2f" },
      }},
    { name = "TOM LO",  note = 43, cmd = "tom_lo",
      params = {
        { id = "tom_lo_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "tom_lo_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "tom_lo_decay", name = "decay", min = 0, max = 1, default = 0.8, fmt = "%.2f" },
      }},
    { name = "TOM MID", note = 47, cmd = "tom_mid",
      params = {
        { id = "tom_mid_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "tom_mid_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "tom_mid_decay", name = "decay", min = 0, max = 1, default = 0.8, fmt = "%.2f" },
      }},
    { name = "TOM HI",  note = 50, cmd = "tom_hi",
      params = {
        { id = "tom_hi_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "tom_hi_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "tom_hi_decay", name = "decay", min = 0, max = 1, default = 0.8, fmt = "%.2f" },
      }},
    { name = "CYMBAL",  note = 49, cmd = "cym",
      params = {
        { id = "cym_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "cym_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "cym_decay", name = "decay", min = 0, max = 1, default = 0.5, fmt = "%.2f" },
        { id = "cym_tone",  name = "tone",  min = 0, max = 1, default = 0.5, fmt = "%.2f" },
      }},
    { name = "RIM",     note = 37, cmd = "rim",
      params = {
        { id = "rim_amp",  name = "amp",  min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "rim_tune", name = "tune", min = -1, max = 1, default = 0, fmt = "%.2f" },
      }},
    { name = "COWBELL", note = 56, cmd = "cow",
      params = {
        { id = "cow_amp",   name = "amp",   min = 0, max = 1, default = 0.8, fmt = "%.2f" },
        { id = "cow_tune",  name = "tune",  min = -1, max = 1, default = 0, fmt = "%.2f" },
        { id = "cow_decay", name = "decay", min = 0, max = 1, default = 0.5, fmt = "%.2f" },
      }},
  }
end

local function trigger_voice(idx, vel)
  local v = voices[idx]
  if v == nil then return end
  local amp_val = params:get(v.params[1].id) * vel
  if v.cmd == "kick" then
    engine.kick(amp_val, params:get("kick_tune"), params:get("kick_decay"),
      params:get("kick_tone"), params:get("kick_click"))
  elseif v.cmd == "snare" then
    engine.snare(amp_val, params:get("snare_tune"), params:get("snare_decay"),
      params:get("snare_tone"), params:get("snare_snappy"))
  elseif v.cmd == "clap" then
    engine.clap(amp_val, params:get("clap_decay"), params:get("clap_tone"))
  elseif v.cmd == "chh" then
    engine.chh(amp_val, params:get("chh_tune"), params:get("chh_decay"), params:get("chh_tone"))
  elseif v.cmd == "ohh" then
    engine.ohh(amp_val, params:get("ohh_tune"), params:get("ohh_decay"), params:get("ohh_tone"))
  elseif v.cmd == "tom_lo" then
    engine.tom_lo(amp_val, params:get("tom_lo_tune"), params:get("tom_lo_decay"))
  elseif v.cmd == "tom_mid" then
    engine.tom_mid(amp_val, params:get("tom_mid_tune"), params:get("tom_mid_decay"))
  elseif v.cmd == "tom_hi" then
    engine.tom_hi(amp_val, params:get("tom_hi_tune"), params:get("tom_hi_decay"))
  elseif v.cmd == "cym" then
    engine.cym(amp_val, params:get("cym_tune"), params:get("cym_decay"), params:get("cym_tone"))
  elseif v.cmd == "rim" then
    engine.rim(amp_val, params:get("rim_tune"))
  elseif v.cmd == "cow" then
    engine.cow(amp_val, params:get("cow_tune"), params:get("cow_decay"))
  end
  flash_voice = idx
  flash_counter = 4
end

local midi_device

function init()
  define_voices()

  -- register params
  for i, v in ipairs(voices) do
    params:add_separator(v.name)
    for _, p in ipairs(v.params) do
      params:add_control(p.id, v.name .. " " .. p.name,
        controlspec.new(p.min, p.max, "lin", 0.01, p.default))
    end
  end

  -- midi
  midi_device = midi.connect()
  midi_device.event = function(data)
    local msg = midi.to_msg(data)
    if msg.type == "note_on" and msg.vel > 0 then
      local idx = note_map[msg.note]
      if idx then
        trigger_voice(idx, msg.vel / 127)
      end
    end
  end

  -- redraw clock
  clock.run(function()
    while true do
      clock.sleep(1 / 15)
      if flash_counter > 0 then
        flash_counter = flash_counter - 1
        if flash_counter == 0 then flash_voice = 0 end
      end
      redraw()
    end
  end)
end

function enc(n, d)
  if n == 1 then
    current_voice = util.clamp(current_voice + d, 1, #voices)
    current_param = 1
  elseif n == 2 then
    current_param = util.clamp(current_param + d, 1, #voices[current_voice].params)
  elseif n == 3 then
    local p = voices[current_voice].params[current_param]
    params:delta(p.id, d)
  end
end

function key(n, z)
  if n == 1 then
    k1_held = (z == 1)
  elseif n == 2 and z == 1 then
    current_voice = util.clamp(current_voice - 1, 1, #voices)
    current_param = 1
  elseif n == 3 and z == 1 then
    if k1_held then
      trigger_voice(current_voice, 1.0)
    else
      current_voice = util.clamp(current_voice + 1, 1, #voices)
      current_param = 1
    end
  end
end

function redraw()
  screen.clear()
  local v = voices[current_voice]

  -- header
  screen.level(15)
  screen.move(2, 8)
  screen.font_size(8)
  screen.text(v.name)
  screen.font_size(8)
  screen.level(4)
  screen.move(88, 8)
  screen.text("MIDI " .. v.note)

  -- flash indicator
  if flash_voice == current_voice and flash_counter > 0 then
    screen.level(15)
    screen.move(122, 8)
    screen.text("*")
  end

  -- separator
  screen.level(2)
  screen.move(0, 12)
  screen.line(128, 12)
  screen.stroke()

  -- params
  local ps = v.params
  for i, p in ipairs(ps) do
    local y = 12 + i * 10
    local val = params:get(p.id)
    local norm = (val - p.min) / (p.max - p.min)

    -- param name
    if i == current_param then
      screen.level(15)
    else
      screen.level(4)
    end
    screen.move(2, y)
    screen.text(p.name)

    -- bar
    local bar_x = 38
    local bar_w = 68
    screen.level(2)
    screen.rect(bar_x, y - 5, bar_w, 4)
    screen.fill()
    if i == current_param then
      screen.level(15)
    else
      screen.level(8)
    end
    screen.rect(bar_x, y - 5, math.floor(norm * bar_w), 4)
    screen.fill()

    -- center mark for bipolar params
    if p.min < 0 then
      screen.level(6)
      screen.move(bar_x + math.floor(bar_w / 2), y - 6)
      screen.line(bar_x + math.floor(bar_w / 2), y)
      screen.stroke()
    end

    -- value
    if i == current_param then
      screen.level(15)
    else
      screen.level(4)
    end
    screen.move(110, y)
    screen.text(string.format(p.fmt, val))
  end

  -- footer
  screen.level(2)
  screen.move(2, 63)
  screen.text(current_voice .. "/" .. #voices)

  screen.update()
end

Engine_Rumble : CroneEngine {
  var openHatSynth;

  *new { arg context, doneCallback;
    ^super.new(context, doneCallback);
  }

  alloc {

    // --- KICK ---
    SynthDef(\rumble_kick, { arg out=0, amp=0.8, tune=0, decay=0.8, tone=0.5, click=0.5;
      var env, pitchEnv, sig, clickSig;
      pitchEnv = EnvGen.ar(Env.perc(0.001, 0.07), doneAction:0) * tune.linlin(-1, 1, 80, 300);
      env = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.15, 1.2)), doneAction:2);
      sig = SinOsc.ar(tune.linlin(-1, 1, 40, 70) + pitchEnv) * env;
      clickSig = Impulse.ar(0) * click * 0.5;
      sig = (sig + clickSig).tanh;
      sig = LPF.ar(sig, tone.linlin(0, 1, 800, 8000));
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- SNARE ---
    SynthDef(\rumble_snare, { arg out=0, amp=0.8, tune=0, decay=0.8, tone=0.5, snappy=0.5;
      var env, sig, body, noise;
      env = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.1, 0.5)), doneAction:2);
      body = SinOsc.ar(tune.linlin(-1, 1, 160, 220)) * EnvGen.ar(Env.perc(0.001, 0.12));
      body = body + (SinOsc.ar(tune.linlin(-1, 1, 300, 400)) * EnvGen.ar(Env.perc(0.001, 0.08)) * 0.6);
      noise = WhiteNoise.ar(1);
      noise = BPF.ar(noise, tone.linlin(0, 1, 3000, 7000), 0.6);
      noise = HPF.ar(noise, tone.linlin(0, 1, 1000, 3000));
      sig = (body * (1 - snappy)) + (noise * snappy * 2);
      sig = sig * env;
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- CLAP ---
    SynthDef(\rumble_clap, { arg out=0, amp=0.8, decay=0.8, tone=0.5;
      var env1, env2, env3, env4, envFinal, sig, noise;
      env1 = EnvGen.ar(Env.perc(0.001, 0.013));
      env2 = EnvGen.ar(Env([0, 1, 0], [0.017, 0.013]));
      env3 = EnvGen.ar(Env([0, 0, 1, 0], [0.031, 0.001, 0.013]));
      env4 = EnvGen.ar(Env([0, 0, 1, 0], [0.045, 0.001, 0.013]));
      envFinal = EnvGen.ar(Env([0, 0, 1, 0], [0.06, 0.001, decay.linlin(0, 1, 0.1, 0.6)]), doneAction:2);
      noise = BPF.ar(WhiteNoise.ar(1), tone.linlin(0, 1, 1000, 3000), 0.7);
      sig = noise * ((env1 + env2 + env3 + env4) * 0.3 + envFinal);
      sig = HPF.ar(sig, 500);
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- CLOSED HI-HAT ---
    SynthDef(\rumble_chh, { arg out=0, amp=0.8, tune=0, decay=0.5, tone=0.5;
      var env, sig;
      env = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.02, 0.08)), doneAction:2);
      sig = Mix.fill(6, { |i|
        Pulse.ar(tune.linlin(-1, 1, 200, 400) * (i + 1) * [1, 1.013, 1.027, 1.042, 1.058, 1.075].at(i), 0.5)
      });
      sig = BPF.ar(sig, tone.linlin(0, 1, 6000, 12000), 0.3);
      sig = HPF.ar(sig, tone.linlin(0, 1, 4000, 8000));
      sig = sig * env;
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- OPEN HI-HAT ---
    SynthDef(\rumble_ohh, { arg out=0, amp=0.8, tune=0, decay=0.5, tone=0.5, gate=1;
      var env, sig;
      env = EnvGen.ar(
        Env.asr(0.001, 1, decay.linlin(0, 1, 0.05, 0.15)),
        gate, doneAction:2
      ) * EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.3, 1.0)), doneAction:0);
      sig = Mix.fill(6, { |i|
        Pulse.ar(tune.linlin(-1, 1, 200, 400) * (i + 1) * [1, 1.013, 1.027, 1.042, 1.058, 1.075].at(i), 0.5)
      });
      sig = BPF.ar(sig, tone.linlin(0, 1, 6000, 12000), 0.3);
      sig = HPF.ar(sig, tone.linlin(0, 1, 4000, 8000));
      sig = sig * env;
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- TOM LO ---
    SynthDef(\rumble_tom_lo, { arg out=0, amp=0.8, tune=0, decay=0.8;
      var env, pitchEnv, sig;
      pitchEnv = EnvGen.ar(Env.perc(0.001, 0.04)) * tune.linlin(-1, 1, 40, 120);
      env = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.15, 0.6)), doneAction:2);
      sig = SinOsc.ar(tune.linlin(-1, 1, 70, 130) + pitchEnv) * env;
      sig = sig.tanh;
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- TOM MID ---
    SynthDef(\rumble_tom_mid, { arg out=0, amp=0.8, tune=0, decay=0.8;
      var env, pitchEnv, sig;
      pitchEnv = EnvGen.ar(Env.perc(0.001, 0.04)) * tune.linlin(-1, 1, 60, 180);
      env = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.12, 0.5)), doneAction:2);
      sig = SinOsc.ar(tune.linlin(-1, 1, 120, 180) + pitchEnv) * env;
      sig = sig.tanh;
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- TOM HI ---
    SynthDef(\rumble_tom_hi, { arg out=0, amp=0.8, tune=0, decay=0.8;
      var env, pitchEnv, sig;
      pitchEnv = EnvGen.ar(Env.perc(0.001, 0.04)) * tune.linlin(-1, 1, 80, 240);
      env = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.1, 0.4)), doneAction:2);
      sig = SinOsc.ar(tune.linlin(-1, 1, 170, 230) + pitchEnv) * env;
      sig = sig.tanh;
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- CYMBAL ---
    SynthDef(\rumble_cym, { arg out=0, amp=0.8, tune=0, decay=0.5, tone=0.5;
      var env, sig;
      env = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.8, 4.0)), doneAction:2);
      sig = Mix.fill(8, { |i|
        Pulse.ar(tune.linlin(-1, 1, 300, 600) * (i + 1) * [1, 1.017, 1.031, 1.046, 1.063, 1.081, 1.1, 1.12].at(i), 0.5)
      });
      sig = BPF.ar(sig, tone.linlin(0, 1, 4000, 10000), 0.4);
      sig = HPF.ar(sig, tone.linlin(0, 1, 3000, 6000));
      sig = sig * env;
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- RIMSHOT ---
    SynthDef(\rumble_rim, { arg out=0, amp=0.8, tune=0;
      var env1, env2, sig;
      env1 = EnvGen.ar(Env.perc(0.0005, 0.006));
      env2 = EnvGen.ar(Env.perc(0.0005, 0.012), doneAction:2);
      sig = SinOsc.ar(tune.linlin(-1, 1, 1600, 2400)) * env1;
      sig = sig + (SinOsc.ar(tune.linlin(-1, 1, 300, 500)) * env2);
      sig = sig.clip2(0.8);
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- COWBELL ---
    SynthDef(\rumble_cow, { arg out=0, amp=0.8, tune=0, decay=0.5;
      var env1, env2, sig;
      env1 = EnvGen.ar(Env.perc(0.001, 0.04));
      env2 = EnvGen.ar(Env.perc(0.001, decay.linlin(0, 1, 0.2, 0.8)), doneAction:2);
      sig = Pulse.ar(tune.linlin(-1, 1, 500, 600), 0.5);
      sig = sig + Pulse.ar(tune.linlin(-1, 1, 500, 600) * 1.5, 0.5);
      sig = BPF.ar(sig, tune.linlin(-1, 1, 900, 1200), 0.4);
      sig = sig * ((env1 * 0.4) + env2);
      Out.ar(out, Pan2.ar(sig * amp, 0));
    }).add;

    // --- COMMANDS ---

    this.addCommand(\kick, "fffff", { arg msg;
      Synth(\rumble_kick, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3], \tone, msg[4], \click, msg[5]
      ], context.xg);
    });

    this.addCommand(\snare, "fffff", { arg msg;
      Synth(\rumble_snare, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3], \tone, msg[4], \snappy, msg[5]
      ], context.xg);
    });

    this.addCommand(\clap, "fff", { arg msg;
      Synth(\rumble_clap, [
        \out, context.out_b,
        \amp, msg[1], \decay, msg[2], \tone, msg[3]
      ], context.xg);
    });

    this.addCommand(\chh, "ffff", { arg msg;
      // choke open hat
      if(openHatSynth.notNil, {
        openHatSynth.set(\gate, 0);
        openHatSynth = nil;
      });
      Synth(\rumble_chh, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3], \tone, msg[4]
      ], context.xg);
    });

    this.addCommand(\ohh, "ffff", { arg msg;
      // choke previous open hat
      if(openHatSynth.notNil, {
        openHatSynth.set(\gate, 0);
      });
      openHatSynth = Synth(\rumble_ohh, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3], \tone, msg[4]
      ], context.xg);
    });

    this.addCommand(\tom_lo, "fff", { arg msg;
      Synth(\rumble_tom_lo, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3]
      ], context.xg);
    });

    this.addCommand(\tom_mid, "fff", { arg msg;
      Synth(\rumble_tom_mid, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3]
      ], context.xg);
    });

    this.addCommand(\tom_hi, "fff", { arg msg;
      Synth(\rumble_tom_hi, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3]
      ], context.xg);
    });

    this.addCommand(\cym, "ffff", { arg msg;
      Synth(\rumble_cym, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3], \tone, msg[4]
      ], context.xg);
    });

    this.addCommand(\rim, "ff", { arg msg;
      Synth(\rumble_rim, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2]
      ], context.xg);
    });

    this.addCommand(\cow, "fff", { arg msg;
      Synth(\rumble_cow, [
        \out, context.out_b,
        \amp, msg[1], \tune, msg[2], \decay, msg[3]
      ], context.xg);
    });
  }

  free {
    if(openHatSynth.notNil, {
      openHatSynth.free;
      openHatSynth = nil;
    });
  }
}

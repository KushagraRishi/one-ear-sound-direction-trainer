import {
  protoOf180f3jzyo7rfj as protoOf,
  coerceIn1xblvmyr0tby6 as coerceIn,
  VOID3gxj6tk5isa35 as VOID,
  initMetadataForObject1cxne3s9w65el as initMetadataForObject,
  Unit_instancev9v8hjid95df as Unit_instance,
  fill1ago2r0ijcfyb as fill,
  round2mrvepag8eey0 as round,
  numberToLong345n6tb1n1i71 as numberToLong,
  charSequenceLength3278n89t01tmv as charSequenceLength,
  charSequenceGet1vxk1y5n17t1z as charSequenceGet,
  _Char___init__impl__6a9atx2gndcvjvc5pke as _Char___init__impl__6a9atx,
  replace3le3ie7l9k8aq as replace,
  joinToString1cxrrlmo0chqs as joinToString,
  listOf1jh22dvmctj1r as listOf,
  listOfvhqybd2zx248 as listOf_0,
  collectionSizeOrDefault36dulx8yinfqm as collectionSizeOrDefault,
  ArrayList_init_$Create$2byt5m5yn22yy as ArrayList_init_$Create$,
  plus310ted5e4i90h as plus,
  THROW_IAE23kobfj9wdoxr as THROW_IAE,
  Enum3alwj03lh1n41 as Enum,
  initMetadataForClassbxx6q50dy2s7 as initMetadataForClass,
  encodeToByteArray1onwao0uakjfh as encodeToByteArray,
  contentEquals1cdp6c846cfdi as contentEquals,
  toString1pkumu07cwy4m as toString,
  IllegalArgumentException_init_$Create$i4126l9nkbuo as IllegalArgumentException_init_$Create$,
  decodeToString1x4faah2liw2p as decodeToString,
  initMetadataForCompanion1wyw17z38v6ac as initMetadataForCompanion,
  Collection1k04j3hzsbod0 as Collection,
  isInterface3d6p8outrmvmk as isInterface,
  copyOfRange3alro60z4hhf8 as copyOfRange,
  FloatCompanionObject_instance1gmrivpej6y77 as FloatCompanionObject_instance,
  floatFromBits1n9d03e2m5i5s as floatFromBits,
  getNumberHashCode2l4nbdcihl25f as getNumberHashCode,
  equals2au1ep9vhcato as equals,
  hashCodeq5arwsb9dgti as hashCode,
  ArrayList_init_$Create$37gc04va6yfo2 as ArrayList_init_$Create$_0,
  to2cs3ny02qtbcb as to,
  checkIndexOverflow3frtmheghr0th as checkIndexOverflow,
  until1jbpn0z3f8lbg as until,
  Long2qws0ah9gnpki as Long,
  charCodeAt1yspne1d8erbm as charCodeAt,
  Char__toInt_impl_vasixdnyockrdnmht5 as Char__toInt_impl_vasixd,
  fromInt1lka3ktyu79a4 as fromInt,
  bitwiseXor10gmbxn4rolze as bitwiseXor,
  multiply18i3gv3wlmcjg as multiply,
  add85si75olwt6n as add,
  shiftRightUnsigned1kzopyqvwpisb as shiftRightUnsigned,
  toNumberlmbpvqo27r53 as toNumber,
  numberToInt1ygmcfwhs2fkq as numberToInt,
  coerceAtMost322komnqp70ag as coerceAtMost,
  equalsLong28bsrfhwvd686 as equalsLong,
  checkCountOverflow1ro2fe1r4xvgf as checkCountOverflow,
  enumEntries20mr21zbe3az4 as enumEntries,
  noWhenBranchMatchedException2a6r7ubxgky5j as noWhenBranchMatchedException,
  mapCapacity1h45rc3eh9p2l as mapCapacity,
  coerceAtLeast2bkz8m9ik7hep as coerceAtLeast,
  LinkedHashMap_init_$Create$1gzy1x4a46gd4 as LinkedHashMap_init_$Create$,
  getValue48kllevslyh6 as getValue,
  defineProp3ur6h3slcvq4x as defineProp,
} from './kotlin-kotlin-stdlib.mjs';
//region block: imports
var imul = Math.imul;
//endregion
//region block: pre-declaration
initMetadataForObject(Angles, 'Angles');
initMetadataForObject(Convolution, 'Convolution');
initMetadataForObject(PilotCsv, 'PilotCsv');
initMetadataForClass(Ear, 'Ear', VOID, Enum);
initMetadataForClass(Side, 'Side', VOID, Enum);
initMetadataForObject(Sides, 'Sides');
initMetadataForClass(EarFilter, 'EarFilter');
initMetadataForCompanion(Companion);
initMetadataForClass(EarFilterSet, 'EarFilterSet');
initMetadataForClass(LittleEndianReader, 'LittleEndianReader');
initMetadataForObject(Fft, 'Fft');
initMetadataForClass(BlockKind, 'BlockKind', VOID, Enum);
initMetadataForClass(Condition, 'Condition', VOID, Enum);
initMetadataForClass(Trial, 'Trial');
initMetadataForClass(Block, 'Block');
initMetadataForClass(DayPlan, 'DayPlan');
initMetadataForObject(PilotProtocol, 'PilotProtocol');
initMetadataForClass(Stereo, 'Stereo');
initMetadataForObject(OneEarRenderer, 'OneEarRenderer');
initMetadataForCompanion(Companion_0);
initMetadataForClass(Rng, 'Rng');
initMetadataForClass(TrialResult, 'TrialResult');
initMetadataForClass(Summary, 'Summary');
initMetadataForObject(Scoring, 'Scoring');
initMetadataForClass(SoundId, 'SoundId', VOID, Enum);
initMetadataForObject(SoundBank, 'SoundBank');
initMetadataForClass(PilotSession, 'PilotSession');
//endregion
function Angles() {
}
protoOf(Angles).x5 = function (deg) {
  var r = deg % 360.0;
  return r < 0 ? r + 360.0 : r;
};
protoOf(Angles).y5 = function (a, b) {
  // Inline function 'kotlin.math.abs' call
  var x = this.x5(a) - this.x5(b);
  var d = Math.abs(x);
  return d > 180.0 ? 360.0 - d : d;
};
protoOf(Angles).z5 = function (deg) {
  return deg * 3.141592653589793 / 180.0;
};
protoOf(Angles).a6 = function (rad) {
  return rad * 180.0 / 3.141592653589793;
};
protoOf(Angles).b6 = function (az1, el1, az2, el2) {
  var a1 = this.z5(az1);
  var e1 = this.z5(el1);
  var a2 = this.z5(az2);
  var e2 = this.z5(el2);
  // Inline function 'kotlin.math.sin' call
  var tmp = Math.sin(e1);
  // Inline function 'kotlin.math.sin' call
  var tmp_0 = tmp * Math.sin(e2);
  // Inline function 'kotlin.math.cos' call
  var tmp_1 = Math.cos(e1);
  // Inline function 'kotlin.math.cos' call
  var tmp_2 = tmp_1 * Math.cos(e2);
  // Inline function 'kotlin.math.cos' call
  var x = a1 - a2;
  var c = tmp_0 + tmp_2 * Math.cos(x);
  // Inline function 'kotlin.math.acos' call
  var x_0 = coerceIn(c, -1.0, 1.0);
  var tmp$ret$5 = Math.acos(x_0);
  return this.a6(tmp$ret$5);
};
protoOf(Angles).c6 = function (az, margin) {
  // Inline function 'kotlin.math.cos' call
  var x = this.z5(az);
  var tmp = Math.cos(x);
  // Inline function 'kotlin.math.sin' call
  var x_0 = this.z5(margin);
  return tmp > Math.sin(x_0);
};
protoOf(Angles).d6 = function (az, margin, $super) {
  margin = margin === VOID ? 10.0 : margin;
  return $super === VOID ? this.c6(az, margin) : $super.c6.call(this, az, margin);
};
protoOf(Angles).e6 = function (az, margin) {
  // Inline function 'kotlin.math.cos' call
  var x = this.z5(az);
  var tmp = Math.cos(x);
  // Inline function 'kotlin.math.sin' call
  var x_0 = this.z5(margin);
  return tmp < -Math.sin(x_0);
};
protoOf(Angles).f6 = function (az, margin, $super) {
  margin = margin === VOID ? 10.0 : margin;
  return $super === VOID ? this.e6(az, margin) : $super.e6.call(this, az, margin);
};
protoOf(Angles).g6 = function (target, answer) {
  return this.d6(target) && this.f6(answer) || (this.f6(target) && this.d6(answer));
};
var Angles_instance;
function Angles_getInstance() {
  return Angles_instance;
}
function Convolution() {
}
protoOf(Convolution).h6 = function (x, h, block) {
  var tmp;
  // Inline function 'kotlin.collections.isEmpty' call
  if (x.length === 0) {
    tmp = true;
  } else {
    // Inline function 'kotlin.collections.isEmpty' call
    tmp = h.length === 0;
  }
  if (tmp)
    return new Float32Array(0);
  var n = Fft_instance.i6((block + h.length | 0) - 1 | 0);
  var hr = new Float64Array(n);
  var hi = new Float64Array(n);
  var inductionVariable = 0;
  var last = h.length - 1 | 0;
  if (inductionVariable <= last)
    do {
      var k = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      hr[k] = h[k];
    }
     while (inductionVariable <= last);
  Fft_instance.j6(hr, hi);
  var y = new Float64Array((x.length + h.length | 0) - 1 | 0);
  var start = 0;
  var re = new Float64Array(n);
  var im = new Float64Array(n);
  while (start < x.length) {
    // Inline function 'kotlin.comparisons.minOf' call
    var b = x.length - start | 0;
    var len = Math.min(block, b);
    fill(re, 0.0);
    fill(im, 0.0);
    var inductionVariable_0 = 0;
    if (inductionVariable_0 < len)
      do {
        var i = inductionVariable_0;
        inductionVariable_0 = inductionVariable_0 + 1 | 0;
        re[i] = x[start + i | 0];
      }
       while (inductionVariable_0 < len);
    Fft_instance.j6(re, im);
    var inductionVariable_1 = 0;
    if (inductionVariable_1 < n)
      do {
        var i_0 = inductionVariable_1;
        inductionVariable_1 = inductionVariable_1 + 1 | 0;
        var r = re[i_0] * hr[i_0] - im[i_0] * hi[i_0];
        var m = re[i_0] * hi[i_0] + im[i_0] * hr[i_0];
        re[i_0] = r;
        im[i_0] = m;
      }
       while (inductionVariable_1 < n);
    Fft_instance.k6(re, im, true);
    var tmp0 = (len + h.length | 0) - 1 | 0;
    // Inline function 'kotlin.comparisons.minOf' call
    var b_0 = y.length - start | 0;
    var outLen = Math.min(tmp0, b_0);
    var inductionVariable_2 = 0;
    if (inductionVariable_2 < outLen)
      do {
        var i_1 = inductionVariable_2;
        inductionVariable_2 = inductionVariable_2 + 1 | 0;
        var _index_0__fvwizt = start + i_1 | 0;
        y[_index_0__fvwizt] = y[_index_0__fvwizt] + re[i_1];
      }
       while (inductionVariable_2 < outLen);
    start = start + block | 0;
  }
  var tmp_0 = 0;
  var tmp_1 = y.length;
  var tmp_2 = new Float32Array(tmp_1);
  while (tmp_0 < tmp_1) {
    var tmp_3 = tmp_0;
    tmp_2[tmp_3] = y[tmp_3];
    tmp_0 = tmp_0 + 1 | 0;
  }
  return tmp_2;
};
protoOf(Convolution).l6 = function (x, h, block, $super) {
  block = block === VOID ? 1024 : block;
  return $super === VOID ? this.h6(x, h, block) : $super.h6.call(this, x, h, block);
};
var Convolution_instance;
function Convolution_getInstance() {
  return Convolution_instance;
}
function fmt($this, v) {
  var r = round(v * 1000) / 1000;
  var tmp;
  var tmp_0;
  // Inline function 'kotlin.math.floor' call
  if (r === Math.floor(r)) {
    // Inline function 'kotlin.math.abs' call
    tmp_0 = Math.abs(r) < 1.0E15;
  } else {
    tmp_0 = false;
  }
  if (tmp_0) {
    tmp = numberToLong(r).toString();
  } else {
    tmp = r.toString();
  }
  return tmp;
}
function escape($this, s) {
  var tmp;
  var tmp$ret$0;
  $l$block: {
    // Inline function 'kotlin.text.any' call
    var inductionVariable = 0;
    while (inductionVariable < charSequenceLength(s)) {
      var element = charSequenceGet(s, inductionVariable);
      inductionVariable = inductionVariable + 1 | 0;
      if (element === _Char___init__impl__6a9atx(44) || element === _Char___init__impl__6a9atx(34) || element === _Char___init__impl__6a9atx(10)) {
        tmp$ret$0 = true;
        break $l$block;
      }
    }
    tmp$ret$0 = false;
  }
  if (tmp$ret$0) {
    tmp = '"' + replace(s, '"', '""') + '"';
  } else {
    tmp = s;
  }
  return tmp;
}
function PilotCsv$write$lambda(line) {
  return joinToString(line, ',', VOID, VOID, VOID, VOID, PilotCsv$write$lambda$lambda);
}
function PilotCsv$write$lambda$lambda(it) {
  return escape(PilotCsv_getInstance(), it);
}
function PilotCsv() {
  PilotCsv_instance = this;
  this.m6_1 = listOf(['participant', 'day', 'block', 'condition', 'muted_ear', 'trial', 'sound', 'gain_db', 'target_az', 'rendered_az', 'rendered_el', 'answer_az', 'error_deg', 'side_correct', 'response_ms']);
}
protoOf(PilotCsv).n6 = function (r) {
  var tmp = r.o6_1.toString();
  var tmp_0 = r.p6_1.toString();
  var tmp_1 = r.t6_1.y6_1.toString();
  var tmp_2 = fmt(this, r.t6_1.b7_1);
  var tmp_3 = fmt(this, r.t6_1.z6_1);
  var tmp_4 = fmt(this, r.u6_1);
  var tmp_5 = fmt(this, r.v6_1);
  var tmp_6 = fmt(this, r.w6_1);
  var tmp_7 = fmt(this, r.c7());
  var tmp0_safe_receiver = r.d7();
  var tmp_8;
  if (tmp0_safe_receiver == null) {
    tmp_8 = null;
  } else {
    // Inline function 'kotlin.let' call
    tmp_8 = tmp0_safe_receiver ? '1' : '0';
  }
  var tmp1_elvis_lhs = tmp_8;
  return listOf([tmp, tmp_0, r.q6_1.v_1, r.r6_1.v_1, r.s6_1.v_1, tmp_1, r.t6_1.a7_1.v_1, tmp_2, tmp_3, tmp_4, tmp_5, tmp_6, tmp_7, tmp1_elvis_lhs == null ? '' : tmp1_elvis_lhs, r.x6_1.toString()]);
};
protoOf(PilotCsv).e7 = function (results) {
  var tmp = listOf_0(this.m6_1);
  // Inline function 'kotlin.collections.map' call
  // Inline function 'kotlin.collections.mapTo' call
  var destination = ArrayList_init_$Create$(collectionSizeOrDefault(results, 10));
  var _iterator__ex2g4s = results.d();
  while (_iterator__ex2g4s.e()) {
    var item = _iterator__ex2g4s.f();
    var tmp$ret$2 = PilotCsv_getInstance().n6(item);
    destination.q1(tmp$ret$2);
  }
  var tmp_0 = plus(tmp, destination);
  return joinToString(tmp_0, '\n', VOID, VOID, VOID, VOID, PilotCsv$write$lambda) + '\n';
};
var PilotCsv_instance;
function PilotCsv_getInstance() {
  if (PilotCsv_instance == null)
    new PilotCsv();
  return PilotCsv_instance;
}
var Ear_LEFT_instance;
var Ear_RIGHT_instance;
function valueOf(value) {
  switch (value) {
    case 'LEFT':
      return Ear_LEFT_getInstance();
    case 'RIGHT':
      return Ear_RIGHT_getInstance();
    default:
      Ear_initEntries();
      THROW_IAE('No enum constant otherside.core.Ear.' + value);
      break;
  }
}
var Ear_entriesInitialized;
function Ear_initEntries() {
  if (Ear_entriesInitialized)
    return Unit_instance;
  Ear_entriesInitialized = true;
  Ear_LEFT_instance = new Ear('LEFT', 0, 0);
  Ear_RIGHT_instance = new Ear('RIGHT', 1, 1);
}
function Ear(name, ordinal, index) {
  Enum.call(this, name, ordinal);
  this.h7_1 = index;
}
protoOf(Ear).i7 = function () {
  return this.equals(Ear_LEFT_getInstance()) ? Ear_RIGHT_getInstance() : Ear_LEFT_getInstance();
};
var Side_DEAF_instance;
var Side_HEARING_instance;
var Side_MIDLINE_instance;
var Side_entriesInitialized;
function Side_initEntries() {
  if (Side_entriesInitialized)
    return Unit_instance;
  Side_entriesInitialized = true;
  Side_DEAF_instance = new Side('DEAF', 0);
  Side_HEARING_instance = new Side('HEARING', 1);
  Side_MIDLINE_instance = new Side('MIDLINE', 2);
}
function Side(name, ordinal) {
  Enum.call(this, name, ordinal);
}
function Sides() {
  this.j7_1 = 1.0E-6;
}
protoOf(Sides).k7 = function (azimuth, muted) {
  var a = Angles_instance.x5(azimuth);
  var tmp;
  var tmp_0;
  if (a < 1.0E-6) {
    tmp_0 = true;
  } else {
    // Inline function 'kotlin.math.abs' call
    var x = a - 180.0;
    tmp_0 = Math.abs(x) < 1.0E-6;
  }
  if (tmp_0) {
    tmp = true;
  } else {
    tmp = a > 360.0 - 1.0E-6;
  }
  if (tmp)
    return Side_MIDLINE_getInstance();
  var left = a < 180.0;
  return left === muted.equals(Ear_LEFT_getInstance()) ? Side_DEAF_getInstance() : Side_HEARING_getInstance();
};
protoOf(Sides).l7 = function (target, answer, muted) {
  var t = this.k7(target, muted);
  if (t.equals(Side_MIDLINE_getInstance()))
    return null;
  return this.k7(answer, muted).equals(t);
};
var Sides_instance;
function Sides_getInstance() {
  return Sides_instance;
}
function Ear_LEFT_getInstance() {
  Ear_initEntries();
  return Ear_LEFT_instance;
}
function Ear_RIGHT_getInstance() {
  Ear_initEntries();
  return Ear_RIGHT_instance;
}
function Side_DEAF_getInstance() {
  Side_initEntries();
  return Side_DEAF_instance;
}
function Side_HEARING_getInstance() {
  Side_initEntries();
  return Side_HEARING_instance;
}
function Side_MIDLINE_getInstance() {
  Side_initEntries();
  return Side_MIDLINE_instance;
}
function EarFilter(azimuth, elevation, left, right) {
  this.m7_1 = azimuth;
  this.n7_1 = elevation;
  this.o7_1 = left;
  this.p7_1 = right;
}
protoOf(EarFilter).q7 = function (ear) {
  return ear.equals(Ear_LEFT_getInstance()) ? this.o7_1 : this.p7_1;
};
function Companion() {
  Companion_instance = this;
  this.r7_1 = encodeToByteArray('AVEAR');
}
protoOf(Companion).s7 = function (bytes) {
  var r = new LittleEndianReader(bytes);
  var magic = r.v7(5);
  // Inline function 'kotlin.require' call
  if (!contentEquals(magic, this.r7_1)) {
    var message = 'not an average-ear file';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  var version = r.w7();
  // Inline function 'kotlin.require' call
  if (!(version === 1)) {
    var message_0 = 'unsupported version ' + version;
    throw IllegalArgumentException_init_$Create$(toString(message_0));
  }
  var count = r.w7();
  var taps = r.w7();
  var rate = r.x7();
  var notice = decodeToString(r.v7(r.w7()));
  // Inline function 'kotlin.require' call
  if (!((1 <= count ? count <= 100000 : false) && (1 <= taps ? taps <= 65536 : false))) {
    var message_1 = 'bad header';
    throw IllegalArgumentException_init_$Create$(toString(message_1));
  }
  var list = ArrayList_init_$Create$(count);
  // Inline function 'kotlin.repeat' call
  var inductionVariable = 0;
  if (inductionVariable < count)
    do {
      var index = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var az = r.x7();
      var el = r.x7();
      var tmp = 0;
      var tmp_0 = new Float32Array(taps);
      while (tmp < taps) {
        tmp_0[tmp] = r.x7();
        tmp = tmp + 1 | 0;
      }
      var left = tmp_0;
      var tmp_1 = 0;
      var tmp_2 = new Float32Array(taps);
      while (tmp_1 < taps) {
        tmp_2[tmp_1] = r.x7();
        tmp_1 = tmp_1 + 1 | 0;
      }
      var right = tmp_2;
      // Inline function 'kotlin.collections.plusAssign' call
      var element = new EarFilter(az, el, left, right);
      list.q1(element);
    }
     while (inductionVariable < count);
  // Inline function 'kotlin.require' call
  if (!(r.y7() === 0)) {
    var message_2 = 'trailing bytes: ' + r.y7();
    throw IllegalArgumentException_init_$Create$(toString(message_2));
  }
  return new EarFilterSet(rate, taps, notice, list);
};
var Companion_instance;
function Companion_getInstance() {
  if (Companion_instance == null)
    new Companion();
  return Companion_instance;
}
function EarFilterSet(sampleRate, taps, notice, filters) {
  Companion_getInstance();
  this.z7_1 = sampleRate;
  this.a8_1 = taps;
  this.b8_1 = notice;
  this.c8_1 = filters;
  // Inline function 'kotlin.collections.isNotEmpty' call
  // Inline function 'kotlin.require' call
  if (!!this.c8_1.m()) {
    var message = 'empty filter set';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  var tmp0 = this.c8_1;
  var tmp$ret$3;
  $l$block_0: {
    // Inline function 'kotlin.collections.all' call
    var tmp;
    if (isInterface(tmp0, Collection)) {
      tmp = tmp0.m();
    } else {
      tmp = false;
    }
    if (tmp) {
      tmp$ret$3 = true;
      break $l$block_0;
    }
    var _iterator__ex2g4s = tmp0.d();
    while (_iterator__ex2g4s.e()) {
      var element = _iterator__ex2g4s.f();
      if (!(element.o7_1.length === this.a8_1 && element.p7_1.length === this.a8_1)) {
        tmp$ret$3 = false;
        break $l$block_0;
      }
    }
    tmp$ret$3 = true;
  }
  // Inline function 'kotlin.require' call
  if (!tmp$ret$3) {
    var message_0 = 'filter length mismatch';
    throw IllegalArgumentException_init_$Create$(toString(message_0));
  }
}
protoOf(EarFilterSet).d8 = function (azimuth, elevation) {
  var best = this.c8_1.o(0);
  var bestAngle = 1.7976931348623157E308;
  var _iterator__ex2g4s = this.c8_1.d();
  while (_iterator__ex2g4s.e()) {
    var f = _iterator__ex2g4s.f();
    var a = Angles_instance.b6(azimuth, elevation, f.m7_1, f.n7_1);
    if (a < bestAngle) {
      bestAngle = a;
      best = f;
    }
  }
  return best;
};
protoOf(EarFilterSet).e8 = function (azimuth, elevation, $super) {
  elevation = elevation === VOID ? 0.0 : elevation;
  return $super === VOID ? this.d8(azimuth, elevation) : $super.d8.call(this, azimuth, elevation);
};
function LittleEndianReader(b) {
  this.t7_1 = b;
  this.u7_1 = 0;
}
protoOf(LittleEndianReader).y7 = function () {
  return this.t7_1.length - this.u7_1 | 0;
};
protoOf(LittleEndianReader).v7 = function (n) {
  // Inline function 'kotlin.require' call
  if (!(n >= 0 && (this.u7_1 + n | 0) <= this.t7_1.length)) {
    var message = 'file too short';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  var out = copyOfRange(this.t7_1, this.u7_1, this.u7_1 + n | 0);
  this.u7_1 = this.u7_1 + n | 0;
  return out;
};
protoOf(LittleEndianReader).w7 = function () {
  // Inline function 'kotlin.require' call
  if (!((this.u7_1 + 4 | 0) <= this.t7_1.length)) {
    var message = 'file too short';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  var v = this.t7_1[this.u7_1] & 255 | (this.t7_1[this.u7_1 + 1 | 0] & 255) << 8 | (this.t7_1[this.u7_1 + 2 | 0] & 255) << 16 | (this.t7_1[this.u7_1 + 3 | 0] & 255) << 24;
  this.u7_1 = this.u7_1 + 4 | 0;
  return v;
};
protoOf(LittleEndianReader).x7 = function () {
  // Inline function 'kotlin.fromBits' call
  var bits = this.w7();
  return floatFromBits(bits);
};
function Fft() {
}
protoOf(Fft).f8 = function (n) {
  return n > 0 && (n & (n - 1 | 0)) === 0;
};
protoOf(Fft).i6 = function (n) {
  var p = 1;
  while (p < n)
    p = p << 1;
  return p;
};
protoOf(Fft).k6 = function (re, im, inverse) {
  var n = re.length;
  // Inline function 'kotlin.require' call
  if (!(im.length === n && this.f8(n))) {
    var message = 'size must be a power of two';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  var j = 0;
  var inductionVariable = 1;
  if (inductionVariable < n)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var bit = n >> 1;
      while (!((j & bit) === 0)) {
        j = j ^ bit;
        bit = bit >> 1;
      }
      j = j ^ bit;
      if (i < j) {
        var t = re[i];
        re[i] = re[j];
        re[j] = t;
        t = im[i];
        im[i] = im[j];
        im[j] = t;
      }
    }
     while (inductionVariable < n);
  var len = 2;
  while (len <= n) {
    var ang = 2 * 3.141592653589793 / len * (inverse ? 1 : -1);
    // Inline function 'kotlin.math.cos' call
    var wr = Math.cos(ang);
    // Inline function 'kotlin.math.sin' call
    var wi = Math.sin(ang);
    var i_0 = 0;
    while (i_0 < n) {
      var cr = 1.0;
      var ci = 0.0;
      var inductionVariable_0 = 0;
      var last = len / 2 | 0;
      if (inductionVariable_0 < last)
        do {
          var k = inductionVariable_0;
          inductionVariable_0 = inductionVariable_0 + 1 | 0;
          var a = i_0 + k | 0;
          var b = a + (len / 2 | 0) | 0;
          var xr = re[b] * cr - im[b] * ci;
          var xi = re[b] * ci + im[b] * cr;
          re[b] = re[a] - xr;
          im[b] = im[a] - xi;
          re[a] = re[a] + xr;
          im[a] = im[a] + xi;
          var ncr = cr * wr - ci * wi;
          ci = cr * wi + ci * wr;
          cr = ncr;
        }
         while (inductionVariable_0 < last);
      i_0 = i_0 + len | 0;
    }
    len = len << 1;
  }
  if (inverse) {
    var inductionVariable_1 = 0;
    if (inductionVariable_1 < n)
      do {
        var i_1 = inductionVariable_1;
        inductionVariable_1 = inductionVariable_1 + 1 | 0;
        re[i_1] = re[i_1] / n;
        im[i_1] = im[i_1] / n;
      }
       while (inductionVariable_1 < n);
  }
};
protoOf(Fft).j6 = function (re, im, inverse, $super) {
  inverse = inverse === VOID ? false : inverse;
  var tmp;
  if ($super === VOID) {
    this.k6(re, im, inverse);
    tmp = Unit_instance;
  } else {
    tmp = $super.k6.call(this, re, im, inverse);
  }
  return tmp;
};
var Fft_instance;
function Fft_getInstance() {
  return Fft_instance;
}
var BlockKind_PRE_TEST_instance;
var BlockKind_POST_TEST_instance;
var BlockKind_PRACTICE_instance;
var BlockKind_REPEAT_instance;
var BlockKind_entriesInitialized;
function BlockKind_initEntries() {
  if (BlockKind_entriesInitialized)
    return Unit_instance;
  BlockKind_entriesInitialized = true;
  BlockKind_PRE_TEST_instance = new BlockKind('PRE_TEST', 0, false, true);
  BlockKind_POST_TEST_instance = new BlockKind('POST_TEST', 1, false, true);
  BlockKind_PRACTICE_instance = new BlockKind('PRACTICE', 2, true, false);
  BlockKind_REPEAT_instance = new BlockKind('REPEAT', 3, false, false);
}
function BlockKind(name, ordinal, feedback, scored) {
  Enum.call(this, name, ordinal);
  this.i8_1 = feedback;
  this.j8_1 = scored;
}
var Condition_PRACTICE_SIDE_instance;
var Condition_REPEAT_SIDE_instance;
var Condition_entriesInitialized;
function Condition_initEntries() {
  if (Condition_entriesInitialized)
    return Unit_instance;
  Condition_entriesInitialized = true;
  Condition_PRACTICE_SIDE_instance = new Condition('PRACTICE_SIDE', 0);
  Condition_REPEAT_SIDE_instance = new Condition('REPEAT_SIDE', 1);
}
function Condition(name, ordinal) {
  Enum.call(this, name, ordinal);
}
function Trial(index, targetAzimuth, sound, gainDb) {
  this.y6_1 = index;
  this.z6_1 = targetAzimuth;
  this.a7_1 = sound;
  this.b7_1 = gainDb;
}
protoOf(Trial).toString = function () {
  return 'Trial(index=' + this.y6_1 + ', targetAzimuth=' + this.z6_1 + ', sound=' + this.a7_1.toString() + ', gainDb=' + this.b7_1 + ')';
};
protoOf(Trial).hashCode = function () {
  var result = this.y6_1;
  result = imul(result, 31) + getNumberHashCode(this.z6_1) | 0;
  result = imul(result, 31) + this.a7_1.hashCode() | 0;
  result = imul(result, 31) + getNumberHashCode(this.b7_1) | 0;
  return result;
};
protoOf(Trial).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Trial))
    return false;
  if (!(this.y6_1 === other.y6_1))
    return false;
  if (!equals(this.z6_1, other.z6_1))
    return false;
  if (!this.a7_1.equals(other.a7_1))
    return false;
  if (!equals(this.b7_1, other.b7_1))
    return false;
  return true;
};
function Block(kind, condition, muted, trials) {
  this.k8_1 = kind;
  this.l8_1 = condition;
  this.m8_1 = muted;
  this.n8_1 = trials;
}
protoOf(Block).o8 = function () {
  return this.k8_1.i8_1;
};
protoOf(Block).toString = function () {
  return 'Block(kind=' + this.k8_1.toString() + ', condition=' + this.l8_1.toString() + ', muted=' + this.m8_1.toString() + ', trials=' + toString(this.n8_1) + ')';
};
protoOf(Block).hashCode = function () {
  var result = this.k8_1.hashCode();
  result = imul(result, 31) + this.l8_1.hashCode() | 0;
  result = imul(result, 31) + this.m8_1.hashCode() | 0;
  result = imul(result, 31) + hashCode(this.n8_1) | 0;
  return result;
};
protoOf(Block).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Block))
    return false;
  if (!this.k8_1.equals(other.k8_1))
    return false;
  if (!this.l8_1.equals(other.l8_1))
    return false;
  if (!this.m8_1.equals(other.m8_1))
    return false;
  if (!equals(this.n8_1, other.n8_1))
    return false;
  return true;
};
function DayPlan(participant, day, blocks) {
  this.p8_1 = participant;
  this.q8_1 = day;
  this.r8_1 = blocks;
}
protoOf(DayPlan).toString = function () {
  return 'DayPlan(participant=' + this.p8_1 + ', day=' + this.q8_1 + ', blocks=' + toString(this.r8_1) + ')';
};
protoOf(DayPlan).hashCode = function () {
  var result = this.p8_1;
  result = imul(result, 31) + this.q8_1 | 0;
  result = imul(result, 31) + hashCode(this.r8_1) | 0;
  return result;
};
protoOf(DayPlan).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof DayPlan))
    return false;
  if (!(this.p8_1 === other.p8_1))
    return false;
  if (!(this.q8_1 === other.q8_1))
    return false;
  if (!equals(this.r8_1, other.r8_1))
    return false;
  return true;
};
function rngFor($this, participant, day, kind, condition) {
  return new Rng(Companion_instance_0.s8('P' + participant + '/D' + day + '/' + kind.toString() + '/' + condition.toString()));
}
function gain($this, rng) {
  return coerceIn(rng.u8() * 2.0, -5.0, 5.0);
}
function testBlock($this, participant, day, kind, condition) {
  var rng = rngFor($this, participant, day, kind, condition);
  // Inline function 'kotlin.collections.mutableListOf' call
  var pairs = ArrayList_init_$Create$_0();
  var _iterator__ex2g4s = $this.b9_1.d();
  while (_iterator__ex2g4s.e()) {
    var t = _iterator__ex2g4s.f();
    var _iterator__ex2g4s_0 = get_entries().d();
    while (_iterator__ex2g4s_0.e()) {
      var s = _iterator__ex2g4s_0.f();
      // Inline function 'kotlin.collections.plusAssign' call
      var element = to(t, s);
      pairs.q1(element);
    }
  }
  rng.c9(pairs);
  // Inline function 'kotlin.collections.mapIndexed' call
  // Inline function 'kotlin.collections.mapIndexedTo' call
  var destination = ArrayList_init_$Create$(collectionSizeOrDefault(pairs, 10));
  var index = 0;
  var _iterator__ex2g4s_1 = pairs.d();
  while (_iterator__ex2g4s_1.e()) {
    var item = _iterator__ex2g4s_1.f();
    var _unary__edvuaz = index;
    index = _unary__edvuaz + 1 | 0;
    var i = checkIndexOverflow(_unary__edvuaz);
    var t_0 = item.v5();
    var s_0 = item.w5();
    var tmp$ret$4 = new Trial(i, t_0, s_0, gain(PilotProtocol_getInstance(), rng));
    destination.q1(tmp$ret$4);
  }
  var trials = destination;
  return new Block(kind, condition, $this.d9(participant, condition), trials);
}
function trainBlock($this, participant, day, condition) {
  var kind = condition.equals(Condition_PRACTICE_SIDE_getInstance()) ? BlockKind_PRACTICE_getInstance() : BlockKind_REPEAT_getInstance();
  var rng = rngFor($this, participant, day, kind, condition);
  var sounds = get_entries();
  // Inline function 'kotlin.collections.mutableListOf' call
  var pairs = ArrayList_init_$Create$_0();
  var iterator = $this.a9_1.d();
  var index = 0;
  while (iterator.e()) {
    var ti = index;
    index = index + 1 | 0;
    var t = iterator.f();
    var inductionVariable = 0;
    if (inductionVariable < 2)
      do {
        var rep = inductionVariable;
        inductionVariable = inductionVariable + 1 | 0;
        // Inline function 'kotlin.collections.plusAssign' call
        var element = to(t, sounds.o(((ti + rep | 0) + day | 0) % sounds.g() | 0));
        pairs.q1(element);
      }
       while (inductionVariable < 2);
  }
  rng.c9(pairs);
  // Inline function 'kotlin.collections.mapIndexed' call
  // Inline function 'kotlin.collections.mapIndexedTo' call
  var destination = ArrayList_init_$Create$(collectionSizeOrDefault(pairs, 10));
  var index_0 = 0;
  var _iterator__ex2g4s = pairs.d();
  while (_iterator__ex2g4s.e()) {
    var item = _iterator__ex2g4s.f();
    var _unary__edvuaz = index_0;
    index_0 = _unary__edvuaz + 1 | 0;
    var i = checkIndexOverflow(_unary__edvuaz);
    var t_0 = item.v5();
    var s = item.w5();
    var tmp$ret$4 = new Trial(i, t_0, s, gain(PilotProtocol_getInstance(), rng));
    destination.q1(tmp$ret$4);
  }
  var trials = destination;
  return new Block(kind, condition, $this.d9(participant, condition), trials);
}
function PilotProtocol() {
  PilotProtocol_instance = this;
  this.v8_1 = 3;
  this.w8_1 = 36;
  this.x8_1 = 48;
  this.y8_1 = 2.0;
  this.z8_1 = 5.0;
  var tmp = this;
  // Inline function 'kotlin.collections.map' call
  var this_0 = until(0, 24);
  // Inline function 'kotlin.collections.mapTo' call
  var destination = ArrayList_init_$Create$(collectionSizeOrDefault(this_0, 10));
  var inductionVariable = this_0.l5_1;
  var last = this_0.m5_1;
  if (inductionVariable <= last)
    do {
      var item = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var tmp$ret$2 = item * 15.0;
      destination.q1(tmp$ret$2);
    }
     while (!(item === last));
  tmp.a9_1 = destination;
  var tmp_0 = this;
  // Inline function 'kotlin.collections.map' call
  var this_1 = until(0, 12);
  // Inline function 'kotlin.collections.mapTo' call
  var destination_0 = ArrayList_init_$Create$(collectionSizeOrDefault(this_1, 10));
  var inductionVariable_0 = this_1.l5_1;
  var last_0 = this_1.m5_1;
  if (inductionVariable_0 <= last_0)
    do {
      var item_0 = inductionVariable_0;
      inductionVariable_0 = inductionVariable_0 + 1 | 0;
      var tmp$ret$5 = 15.0 + item_0 * 30.0;
      destination_0.q1(tmp$ret$5);
    }
     while (!(item_0 === last_0));
  tmp_0.b9_1 = destination_0;
}
protoOf(PilotProtocol).e9 = function (participant) {
  return (participant % 2 | 0) === 1 ? Ear_LEFT_getInstance() : Ear_RIGHT_getInstance();
};
protoOf(PilotProtocol).d9 = function (participant, condition) {
  return condition.equals(Condition_PRACTICE_SIDE_getInstance()) ? this.e9(participant) : this.e9(participant).i7();
};
protoOf(PilotProtocol).f9 = function (participant, day) {
  // Inline function 'kotlin.require' call
  if (!(participant >= 1)) {
    var message = 'participant numbers start at 1';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  // Inline function 'kotlin.require' call
  if (!(1 <= day ? day <= 3 : false)) {
    var message_0 = 'day must be 1 to 3';
    throw IllegalArgumentException_init_$Create$(toString(message_0));
  }
  // Inline function 'kotlin.collections.mutableListOf' call
  var blocks = ArrayList_init_$Create$_0();
  if (day === 1) {
    // Inline function 'kotlin.collections.plusAssign' call
    var element = testBlock(this, participant, day, BlockKind_PRE_TEST_getInstance(), Condition_PRACTICE_SIDE_getInstance());
    blocks.q1(element);
    // Inline function 'kotlin.collections.plusAssign' call
    var element_0 = testBlock(this, participant, day, BlockKind_PRE_TEST_getInstance(), Condition_REPEAT_SIDE_getInstance());
    blocks.q1(element_0);
  }
  var practiceFirst = (day % 2 | 0) === 1;
  var order = practiceFirst ? listOf([Condition_PRACTICE_SIDE_getInstance(), Condition_REPEAT_SIDE_getInstance()]) : listOf([Condition_REPEAT_SIDE_getInstance(), Condition_PRACTICE_SIDE_getInstance()]);
  var _iterator__ex2g4s = order.d();
  while (_iterator__ex2g4s.e()) {
    var c = _iterator__ex2g4s.f();
    // Inline function 'kotlin.collections.plusAssign' call
    var element_1 = trainBlock(this, participant, day, c);
    blocks.q1(element_1);
  }
  if (day === 3) {
    // Inline function 'kotlin.collections.plusAssign' call
    var element_2 = testBlock(this, participant, day, BlockKind_POST_TEST_getInstance(), Condition_PRACTICE_SIDE_getInstance());
    blocks.q1(element_2);
    // Inline function 'kotlin.collections.plusAssign' call
    var element_3 = testBlock(this, participant, day, BlockKind_POST_TEST_getInstance(), Condition_REPEAT_SIDE_getInstance());
    blocks.q1(element_3);
  }
  return new DayPlan(participant, day, blocks);
};
var PilotProtocol_instance;
function PilotProtocol_getInstance() {
  if (PilotProtocol_instance == null)
    new PilotProtocol();
  return PilotProtocol_instance;
}
function BlockKind_PRE_TEST_getInstance() {
  BlockKind_initEntries();
  return BlockKind_PRE_TEST_instance;
}
function BlockKind_POST_TEST_getInstance() {
  BlockKind_initEntries();
  return BlockKind_POST_TEST_instance;
}
function BlockKind_PRACTICE_getInstance() {
  BlockKind_initEntries();
  return BlockKind_PRACTICE_instance;
}
function BlockKind_REPEAT_getInstance() {
  BlockKind_initEntries();
  return BlockKind_REPEAT_instance;
}
function Condition_PRACTICE_SIDE_getInstance() {
  Condition_initEntries();
  return Condition_PRACTICE_SIDE_instance;
}
function Condition_REPEAT_SIDE_getInstance() {
  Condition_initEntries();
  return Condition_REPEAT_SIDE_instance;
}
function Stereo(left, right) {
  this.g9_1 = left;
  this.h9_1 = right;
}
function dbToGain(db) {
  // Inline function 'kotlin.math.pow' call
  var x = db / 20.0;
  return Math.pow(10.0, x);
}
function OneEarRenderer() {
}
protoOf(OneEarRenderer).i9 = function (sound, filter, muted, gainDb) {
  var g = dbToGain(gainDb);
  var tmp = 0;
  var tmp_0 = sound.length;
  var tmp_1 = new Float32Array(tmp_0);
  while (tmp < tmp_0) {
    var tmp_2 = tmp;
    tmp_1[tmp_2] = sound[tmp_2] * g;
    tmp = tmp + 1 | 0;
  }
  var scaled = tmp_1;
  var hearing = muted.i7();
  var wet = Convolution_instance.l6(scaled, filter.q7(hearing));
  var silent = new Float32Array(wet.length);
  return hearing.equals(Ear_LEFT_getInstance()) ? new Stereo(wet, silent) : new Stereo(silent, wet);
};
var OneEarRenderer_instance;
function OneEarRenderer_getInstance() {
  return OneEarRenderer_instance;
}
function Companion_0() {
}
protoOf(Companion_0).s8 = function (text) {
  var h = new Long(-2078137563, -873292572);
  var inductionVariable = 0;
  var last = text.length;
  while (inductionVariable < last) {
    var ch = charCodeAt(text, inductionVariable);
    inductionVariable = inductionVariable + 1 | 0;
    var tmp = h;
    // Inline function 'kotlin.code' call
    var tmp$ret$0 = Char__toInt_impl_vasixd(ch);
    h = bitwiseXor(tmp, fromInt(tmp$ret$0));
    h = multiply(h, new Long(435, 256));
  }
  return h;
};
var Companion_instance_0;
function Companion_getInstance_0() {
  return Companion_instance_0;
}
function Rng(seed) {
  this.t8_1 = seed;
}
protoOf(Rng).j9 = function () {
  this.t8_1 = add(this.t8_1, new Long(2135587861, -1640531527));
  var z = this.t8_1;
  z = multiply(bitwiseXor(z, shiftRightUnsigned(z, 30)), new Long(484763065, -1084733587));
  z = multiply(bitwiseXor(z, shiftRightUnsigned(z, 27)), new Long(321982955, -1798288965));
  return bitwiseXor(z, shiftRightUnsigned(z, 31));
};
protoOf(Rng).k9 = function () {
  return toNumber(shiftRightUnsigned(this.j9(), 11)) / toNumber(new Long(0, 2097152));
};
protoOf(Rng).l9 = function (bound) {
  // Inline function 'kotlin.require' call
  // Inline function 'kotlin.require' call
  if (!(bound > 0)) {
    var message = 'Failed requirement.';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  return coerceAtMost(numberToInt(this.k9() * bound), bound - 1 | 0);
};
protoOf(Rng).u8 = function () {
  var u = this.k9();
  while (u <= 1.0E-300)
    u = this.k9();
  var tmp = -2.0;
  // Inline function 'kotlin.math.ln' call
  var x = u;
  // Inline function 'kotlin.math.sqrt' call
  var x_0 = tmp * Math.log(x);
  var tmp_0 = Math.sqrt(x_0);
  // Inline function 'kotlin.math.cos' call
  var x_1 = 2.0 * 3.141592653589793 * this.k9();
  return tmp_0 * Math.cos(x_1);
};
protoOf(Rng).c9 = function (list) {
  var inductionVariable = list.g() - 1 | 0;
  if (1 <= inductionVariable)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + -1 | 0;
      var j = this.l9(i + 1 | 0);
      var t = list.o(i);
      list.x1(i, list.o(j));
      list.x1(j, t);
    }
     while (1 <= inductionVariable);
};
function TrialResult(participant, day, kind, condition, muted, trial, renderedAzimuth, renderedElevation, answerAzimuth, responseMs) {
  this.o6_1 = participant;
  this.p6_1 = day;
  this.q6_1 = kind;
  this.r6_1 = condition;
  this.s6_1 = muted;
  this.t6_1 = trial;
  this.u6_1 = renderedAzimuth;
  this.v6_1 = renderedElevation;
  this.w6_1 = answerAzimuth;
  this.x6_1 = responseMs;
}
protoOf(TrialResult).c7 = function () {
  return Angles_instance.y5(this.t6_1.z6_1, this.w6_1);
};
protoOf(TrialResult).d7 = function () {
  return Sides_instance.l7(this.t6_1.z6_1, this.w6_1, this.s6_1);
};
protoOf(TrialResult).m9 = function () {
  return Angles_instance.g6(this.t6_1.z6_1, this.w6_1);
};
protoOf(TrialResult).toString = function () {
  return 'TrialResult(participant=' + this.o6_1 + ', day=' + this.p6_1 + ', kind=' + this.q6_1.toString() + ', condition=' + this.r6_1.toString() + ', muted=' + this.s6_1.toString() + ', trial=' + this.t6_1.toString() + ', renderedAzimuth=' + this.u6_1 + ', renderedElevation=' + this.v6_1 + ', answerAzimuth=' + this.w6_1 + ', responseMs=' + this.x6_1.toString() + ')';
};
protoOf(TrialResult).hashCode = function () {
  var result = this.o6_1;
  result = imul(result, 31) + this.p6_1 | 0;
  result = imul(result, 31) + this.q6_1.hashCode() | 0;
  result = imul(result, 31) + this.r6_1.hashCode() | 0;
  result = imul(result, 31) + this.s6_1.hashCode() | 0;
  result = imul(result, 31) + this.t6_1.hashCode() | 0;
  result = imul(result, 31) + getNumberHashCode(this.u6_1) | 0;
  result = imul(result, 31) + getNumberHashCode(this.v6_1) | 0;
  result = imul(result, 31) + getNumberHashCode(this.w6_1) | 0;
  result = imul(result, 31) + this.x6_1.hashCode() | 0;
  return result;
};
protoOf(TrialResult).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof TrialResult))
    return false;
  if (!(this.o6_1 === other.o6_1))
    return false;
  if (!(this.p6_1 === other.p6_1))
    return false;
  if (!this.q6_1.equals(other.q6_1))
    return false;
  if (!this.r6_1.equals(other.r6_1))
    return false;
  if (!this.s6_1.equals(other.s6_1))
    return false;
  if (!this.t6_1.equals(other.t6_1))
    return false;
  if (!equals(this.u6_1, other.u6_1))
    return false;
  if (!equals(this.v6_1, other.v6_1))
    return false;
  if (!equals(this.w6_1, other.w6_1))
    return false;
  if (!equalsLong(this.x6_1, other.x6_1))
    return false;
  return true;
};
function Summary(trials, sidedTrials, sideCorrect, meanError, frontBackConfusions) {
  this.n9_1 = trials;
  this.o9_1 = sidedTrials;
  this.p9_1 = sideCorrect;
  this.q9_1 = meanError;
  this.r9_1 = frontBackConfusions;
}
protoOf(Summary).s9 = function () {
  return this.o9_1 === 0 ? NaN : this.p9_1 / this.o9_1;
};
protoOf(Summary).toString = function () {
  return 'Summary(trials=' + this.n9_1 + ', sidedTrials=' + this.o9_1 + ', sideCorrect=' + this.p9_1 + ', meanError=' + this.q9_1 + ', frontBackConfusions=' + this.r9_1 + ')';
};
protoOf(Summary).hashCode = function () {
  var result = this.n9_1;
  result = imul(result, 31) + this.o9_1 | 0;
  result = imul(result, 31) + this.p9_1 | 0;
  result = imul(result, 31) + getNumberHashCode(this.q9_1) | 0;
  result = imul(result, 31) + this.r9_1 | 0;
  return result;
};
protoOf(Summary).equals = function (other) {
  if (this === other)
    return true;
  if (!(other instanceof Summary))
    return false;
  if (!(this.n9_1 === other.n9_1))
    return false;
  if (!(this.o9_1 === other.o9_1))
    return false;
  if (!(this.p9_1 === other.p9_1))
    return false;
  if (!equals(this.q9_1, other.q9_1))
    return false;
  if (!(this.r9_1 === other.r9_1))
    return false;
  return true;
};
function Scoring() {
}
protoOf(Scoring).t9 = function (results) {
  // Inline function 'kotlin.collections.mapNotNull' call
  // Inline function 'kotlin.collections.mapNotNullTo' call
  var destination = ArrayList_init_$Create$_0();
  // Inline function 'kotlin.collections.forEach' call
  var _iterator__ex2g4s = results.d();
  while (_iterator__ex2g4s.e()) {
    var element = _iterator__ex2g4s.f();
    var tmp0_safe_receiver = element.d7();
    if (tmp0_safe_receiver == null)
      null;
    else {
      // Inline function 'kotlin.let' call
      destination.q1(tmp0_safe_receiver);
    }
  }
  var sided = destination;
  var tmp = results.g();
  var tmp_0 = sided.g();
  var tmp$ret$7;
  $l$block: {
    // Inline function 'kotlin.collections.count' call
    var tmp_1;
    if (isInterface(sided, Collection)) {
      tmp_1 = sided.m();
    } else {
      tmp_1 = false;
    }
    if (tmp_1) {
      tmp$ret$7 = 0;
      break $l$block;
    }
    var count = 0;
    var _iterator__ex2g4s_0 = sided.d();
    while (_iterator__ex2g4s_0.e()) {
      var element_0 = _iterator__ex2g4s_0.f();
      if (element_0) {
        count = count + 1 | 0;
        checkCountOverflow(count);
      }
    }
    tmp$ret$7 = count;
  }
  var tmp_2 = tmp$ret$7;
  var tmp_3;
  if (results.m()) {
    tmp_3 = NaN;
  } else {
    // Inline function 'kotlin.collections.sumOf' call
    var sum = 0;
    var _iterator__ex2g4s_1 = results.d();
    while (_iterator__ex2g4s_1.e()) {
      var element_1 = _iterator__ex2g4s_1.f();
      var tmp_4 = sum;
      sum = tmp_4 + element_1.c7();
    }
    tmp_3 = sum / results.g();
  }
  var tmp_5 = tmp_3;
  var tmp$ret$11;
  $l$block_0: {
    // Inline function 'kotlin.collections.count' call
    var tmp_6;
    if (isInterface(results, Collection)) {
      tmp_6 = results.m();
    } else {
      tmp_6 = false;
    }
    if (tmp_6) {
      tmp$ret$11 = 0;
      break $l$block_0;
    }
    var count_0 = 0;
    var _iterator__ex2g4s_2 = results.d();
    while (_iterator__ex2g4s_2.e()) {
      var element_2 = _iterator__ex2g4s_2.f();
      if (element_2.m9()) {
        count_0 = count_0 + 1 | 0;
        checkCountOverflow(count_0);
      }
    }
    tmp$ret$11 = count_0;
  }
  return new Summary(tmp, tmp_0, tmp_2, tmp_5, tmp$ret$11);
};
var Scoring_instance;
function Scoring_getInstance() {
  return Scoring_instance;
}
var SoundId_BELL_instance;
var SoundId_KNOCK_instance;
var SoundId_NOISE_instance;
function values() {
  return [SoundId_BELL_getInstance(), SoundId_KNOCK_getInstance(), SoundId_NOISE_getInstance()];
}
function get_entries() {
  if ($ENTRIES == null)
    $ENTRIES = enumEntries(values());
  return $ENTRIES;
}
var SoundId_entriesInitialized;
function SoundId_initEntries() {
  if (SoundId_entriesInitialized)
    return Unit_instance;
  SoundId_entriesInitialized = true;
  SoundId_BELL_instance = new SoundId('BELL', 0, 'bell');
  SoundId_KNOCK_instance = new SoundId('KNOCK', 1, 'knock');
  SoundId_NOISE_instance = new SoundId('NOISE', 2, 'noise burst');
}
var $ENTRIES;
function SoundId(name, ordinal, label) {
  Enum.call(this, name, ordinal);
  this.w9_1 = label;
}
function applyRamps($this, x, sampleRate, onMs, offMs) {
  var on = coerceAtMost(numberToInt(onMs * sampleRate / 1000), x.length);
  var off = coerceAtMost(numberToInt(offMs * sampleRate / 1000), x.length);
  var inductionVariable = 0;
  if (inductionVariable < on)
    do {
      var i = inductionVariable;
      inductionVariable = inductionVariable + 1 | 0;
      var tmp = x[i];
      // Inline function 'kotlin.math.cos' call
      var x_0 = 3.141592653589793 * i / on;
      x[i] = tmp * (0.5 * (1 - Math.cos(x_0)));
    }
     while (inductionVariable < on);
  var inductionVariable_0 = 0;
  if (inductionVariable_0 < off)
    do {
      var i_0 = inductionVariable_0;
      inductionVariable_0 = inductionVariable_0 + 1 | 0;
      var _index_0__fvwizt = (x.length - 1 | 0) - i_0 | 0;
      var tmp_0 = x[_index_0__fvwizt];
      // Inline function 'kotlin.math.cos' call
      var x_1 = 3.141592653589793 * i_0 / off;
      x[_index_0__fvwizt] = tmp_0 * (0.5 * (1 - Math.cos(x_1)));
    }
     while (inductionVariable_0 < off);
}
function normaliseRms($this, x, db) {
  var s = 0.0;
  var inductionVariable = 0;
  var last = x.length;
  while (inductionVariable < last) {
    var v = x[inductionVariable];
    inductionVariable = inductionVariable + 1 | 0;
    s = s + v * v;
  }
  // Inline function 'kotlin.math.sqrt' call
  var x_0 = s / x.length;
  var rms = Math.sqrt(x_0);
  var g = dbToGain(db) / rms;
  var inductionVariable_0 = 0;
  var last_0 = x.length - 1 | 0;
  if (inductionVariable_0 <= last_0)
    do {
      var i = inductionVariable_0;
      inductionVariable_0 = inductionVariable_0 + 1 | 0;
      x[i] = x[i] * g;
    }
     while (inductionVariable_0 <= last_0);
}
function SoundBank() {
  this.x9_1 = 44100;
  this.y9_1 = 300;
  this.z9_1 = -26.0;
}
protoOf(SoundBank).aa = function (id, sampleRate) {
  var n = imul(sampleRate, 300) / 1000 | 0;
  var x = new Float64Array(n);
  switch (id.w_1) {
    case 0:
      var f0 = 2400.0;
      // Inline function 'kotlin.doubleArrayOf' call

      var partials = new Float64Array([1.0, 1.52, 2.76, 3.9]);
      // Inline function 'kotlin.doubleArrayOf' call

      var amps = new Float64Array([1.0, 0.7, 0.45, 0.3]);
      // Inline function 'kotlin.doubleArrayOf' call

      var decay = new Float64Array([9.0, 12.0, 16.0, 22.0]);
      var inductionVariable = 0;
      if (inductionVariable < n)
        do {
          var i = inductionVariable;
          inductionVariable = inductionVariable + 1 | 0;
          var t = i / sampleRate;
          var s = 0.0;
          var inductionVariable_0 = 0;
          var last = partials.length - 1 | 0;
          if (inductionVariable_0 <= last)
            do {
              var k = inductionVariable_0;
              inductionVariable_0 = inductionVariable_0 + 1 | 0;
              var tmp = s;
              var tmp_0 = amps[k];
              // Inline function 'kotlin.math.exp' call
              var x_0 = -decay[k] * t;
              var tmp_1 = tmp_0 * Math.exp(x_0);
              // Inline function 'kotlin.math.sin' call
              var x_1 = 2 * 3.141592653589793 * f0 * partials[k] * t;
              s = tmp + tmp_1 * Math.sin(x_1);
            }
             while (inductionVariable_0 <= last);
          x[i] = s;
        }
         while (inductionVariable < n);
      break;
    case 1:
      var rng = new Rng(Companion_instance_0.s8('knock'));
      var inductionVariable_1 = 0;
      if (inductionVariable_1 < n)
        do {
          var i_0 = inductionVariable_1;
          inductionVariable_1 = inductionVariable_1 + 1 | 0;
          var t_0 = i_0 / sampleRate;
          // Inline function 'kotlin.math.exp' call
          var x_2 = -38.0 * t_0;
          var tmp_2 = 0.9 * Math.exp(x_2);
          // Inline function 'kotlin.math.sin' call
          var x_3 = 2 * 3.141592653589793 * 190.0 * t_0;
          var tmp_3 = tmp_2 * Math.sin(x_3);
          // Inline function 'kotlin.math.exp' call
          var x_4 = -60.0 * t_0;
          var tmp_4 = 0.6 * Math.exp(x_4);
          // Inline function 'kotlin.math.sin' call
          var x_5 = 2 * 3.141592653589793 * 620.0 * t_0;
          var s_0 = tmp_3 + tmp_4 * Math.sin(x_5);
          if (t_0 < 0.004)
            s_0 = s_0 + 0.8 * (1 - t_0 / 0.004) * rng.u8();
          x[i_0] = s_0;
        }
         while (inductionVariable_1 < n);
      break;
    case 2:
      var rng_0 = new Rng(Companion_instance_0.s8('noise'));
      var inductionVariable_2 = 0;
      if (inductionVariable_2 < n)
        do {
          var i_1 = inductionVariable_2;
          inductionVariable_2 = inductionVariable_2 + 1 | 0;
          x[i_1] = rng_0.u8();
        }
         while (inductionVariable_2 < n);
      break;
    default:
      noWhenBranchMatchedException();
      break;
  }
  applyRamps(this, x, sampleRate, id.equals(SoundId_NOISE_getInstance()) ? 10.0 : 2.0, 10.0);
  normaliseRms(this, x, -26.0);
  var tmp_5 = 0;
  var tmp_6 = new Float32Array(n);
  while (tmp_5 < n) {
    var tmp_7 = tmp_5;
    tmp_6[tmp_7] = x[tmp_7];
    tmp_5 = tmp_5 + 1 | 0;
  }
  return tmp_6;
};
protoOf(SoundBank).ba = function (id, sampleRate, $super) {
  sampleRate = sampleRate === VOID ? 44100 : sampleRate;
  return $super === VOID ? this.aa(id, sampleRate) : $super.aa.call(this, id, sampleRate);
};
var SoundBank_instance;
function SoundBank_getInstance() {
  return SoundBank_instance;
}
function SoundId_BELL_getInstance() {
  SoundId_initEntries();
  return SoundId_BELL_instance;
}
function SoundId_KNOCK_getInstance() {
  SoundId_initEntries();
  return SoundId_KNOCK_instance;
}
function SoundId_NOISE_getInstance() {
  SoundId_initEntries();
  return SoundId_NOISE_instance;
}
function indexOfNext($this) {
  var n = $this.ea_1.g();
  var iterator = $this.da_1.r8_1.d();
  var index = 0;
  while (iterator.e()) {
    var bi = index;
    index = index + 1 | 0;
    var block = iterator.f();
    if (n < block.n8_1.g())
      return to(bi, n);
    n = n - block.n8_1.g() | 0;
  }
  return null;
}
function PilotSession(filterBytes, participant, day) {
  this.participant = participant;
  this.day = day;
  this.ca_1 = Companion_getInstance().s7(filterBytes);
  this.da_1 = PilotProtocol_getInstance().f9(this.participant, this.day);
  var tmp = this;
  // Inline function 'kotlin.collections.mutableListOf' call
  tmp.ea_1 = ArrayList_init_$Create$_0();
  var tmp_0 = this;
  // Inline function 'kotlin.collections.associateWith' call
  var this_0 = get_entries();
  var result = LinkedHashMap_init_$Create$(coerceAtLeast(mapCapacity(collectionSizeOrDefault(this_0, 10)), 16));
  // Inline function 'kotlin.collections.associateWithTo' call
  var _iterator__ex2g4s = this_0.d();
  while (_iterator__ex2g4s.e()) {
    var element = _iterator__ex2g4s.f();
    var tmp$ret$3 = SoundBank_instance.ba(element);
    result.f2(element, tmp$ret$3);
  }
  tmp_0.fa_1 = result;
}
protoOf(PilotSession).ga = function () {
  return this.participant;
};
protoOf(PilotSession).ha = function () {
  return this.day;
};
protoOf(PilotSession).ia = function () {
  return this.ca_1.z7_1;
};
protoOf(PilotSession).ja = function () {
  return this.da_1.r8_1.g();
};
protoOf(PilotSession).ka = function () {
  return this.ca_1.b8_1;
};
protoOf(PilotSession).blockKind = function (b) {
  return this.da_1.r8_1.o(b).k8_1.v_1;
};
protoOf(PilotSession).blockMuted = function (b) {
  return this.da_1.r8_1.o(b).m8_1.v_1;
};
protoOf(PilotSession).blockFeedback = function (b) {
  return this.da_1.r8_1.o(b).o8();
};
protoOf(PilotSession).blockLength = function (b) {
  return this.da_1.r8_1.o(b).n8_1.g();
};
protoOf(PilotSession).trialTarget = function (b, t) {
  return this.da_1.r8_1.o(b).n8_1.o(t).z6_1;
};
protoOf(PilotSession).trialSound = function (b, t) {
  return this.da_1.r8_1.o(b).n8_1.o(t).a7_1.w9_1;
};
protoOf(PilotSession).answeredCount = function () {
  return this.ea_1.g();
};
protoOf(PilotSession).renderTrial = function (b, t) {
  var block = this.da_1.r8_1.o(b);
  var trial = block.n8_1.o(t);
  var s = OneEarRenderer_instance.i9(getValue(this.fa_1, trial.a7_1), this.ca_1.e8(trial.z6_1), block.m8_1, trial.b7_1);
  // Inline function 'kotlin.arrayOf' call
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  return [s.g9_1, s.h9_1];
};
protoOf(PilotSession).answer = function (b, t, answerAzimuth, responseMs) {
  var expected = indexOfNext(this);
  // Inline function 'kotlin.require' call
  if (!(!(expected == null) && expected.t5_1 === b && expected.u5_1 === t)) {
    var message = 'answer out of order';
    throw IllegalArgumentException_init_$Create$(toString(message));
  }
  var block = this.da_1.r8_1.o(b);
  var trial = block.n8_1.o(t);
  var f = this.ca_1.e8(trial.z6_1);
  var r = new TrialResult(this.participant, this.day, block.k8_1, block.l8_1, block.m8_1, trial, f.m7_1, f.n7_1, Angles_instance.x5(answerAzimuth), fromInt(responseMs));
  // Inline function 'kotlin.collections.plusAssign' call
  this.ea_1.q1(r);
  return r.c7();
};
protoOf(PilotSession).next = function () {
  var tmp0_safe_receiver = indexOfNext(this);
  var tmp;
  if (tmp0_safe_receiver == null) {
    tmp = null;
  } else {
    // Inline function 'kotlin.let' call
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp = [tmp0_safe_receiver.t5_1, tmp0_safe_receiver.u5_1];
  }
  var tmp1_elvis_lhs = tmp;
  var tmp_0;
  if (tmp1_elvis_lhs == null) {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp_0 = [];
  } else {
    tmp_0 = tmp1_elvis_lhs;
  }
  return tmp_0;
};
protoOf(PilotSession).blockSummary = function (b) {
  var block = this.da_1.r8_1.o(b);
  var tmp = Scoring_instance;
  // Inline function 'kotlin.collections.filter' call
  var tmp0 = this.ea_1;
  // Inline function 'kotlin.collections.filterTo' call
  var destination = ArrayList_init_$Create$_0();
  var _iterator__ex2g4s = tmp0.d();
  while (_iterator__ex2g4s.e()) {
    var element = _iterator__ex2g4s.f();
    if (element.q6_1.equals(block.k8_1) && element.r6_1.equals(block.l8_1)) {
      destination.q1(element);
    }
  }
  var s = tmp.t9(destination);
  // Inline function 'kotlin.arrayOf' call
  // Inline function 'kotlin.js.unsafeCast' call
  // Inline function 'kotlin.js.asDynamic' call
  return [s.s9(), s.q9_1, s.n9_1];
};
protoOf(PilotSession).csv = function () {
  return PilotCsv_getInstance().e7(this.ea_1);
};
protoOf(PilotSession).channelCheck = function (ear) {
  var n = 13230;
  var rng = new Rng(Companion_instance_0.s8('check'));
  var tmp = 0;
  var tmp_0 = new Float32Array(n);
  while (tmp < n) {
    var tmp_1 = tmp;
    var tmp_2 = 0.05 * rng.u8();
    // Inline function 'kotlin.math.sin' call
    var x = 3.141592653589793 * tmp_1 / n;
    tmp_0[tmp_1] = tmp_2 * Math.sin(x);
    tmp = tmp + 1 | 0;
  }
  var x_0 = tmp_0;
  var silent = new Float32Array(n);
  var tmp_3;
  if (valueOf(ear).equals(Ear_LEFT_getInstance())) {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp_3 = [x_0, silent];
  } else {
    // Inline function 'kotlin.arrayOf' call
    // Inline function 'kotlin.js.unsafeCast' call
    // Inline function 'kotlin.js.asDynamic' call
    tmp_3 = [silent, x_0];
  }
  return tmp_3;
};
//region block: post-declaration
defineProp(protoOf(PilotSession), 'sampleRate', protoOf(PilotSession).ia);
defineProp(protoOf(PilotSession), 'blockCount', protoOf(PilotSession).ja);
defineProp(protoOf(PilotSession), 'notice', protoOf(PilotSession).ka);
//endregion
//region block: init
Angles_instance = new Angles();
Convolution_instance = new Convolution();
Sides_instance = new Sides();
Fft_instance = new Fft();
OneEarRenderer_instance = new OneEarRenderer();
Companion_instance_0 = new Companion_0();
Scoring_instance = new Scoring();
SoundBank_instance = new SoundBank();
//endregion
//region block: exports
export {
  PilotSession as PilotSession,
};
//endregion

//# sourceMappingURL=one-ear-sound-direction-trainer-core.mjs.map

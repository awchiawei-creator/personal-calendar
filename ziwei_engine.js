/* 个人万年历 v11 · 离线紫微斗数排盘引擎（通行三合派安星诀） */
(function (global) {
  'use strict';

  const STEMS = ['甲', '乙', '丙', '丁', '戊', '己', '庚', '辛', '壬', '癸'];
  const BRANCHES = ['子', '丑', '寅', '卯', '辰', '巳', '午', '未', '申', '酉', '戌', '亥'];
  const ZODIAC = ['鼠', '牛', '虎', '兔', '龙', '蛇', '马', '羊', '猴', '鸡', '狗', '猪'];
  const HOUR_LABELS = [
    '早子时 00:00-00:59', '丑时 01:00-02:59', '寅时 03:00-04:59', '卯时 05:00-06:59',
    '辰时 07:00-08:59', '巳时 09:00-10:59', '午时 11:00-12:59', '未时 13:00-14:59',
    '申时 15:00-16:59', '酉时 17:00-18:59', '戌时 19:00-20:59', '亥时 21:00-22:59',
    '晚子时 23:00-23:59'
  ];

  const PALACE_NAMES = [
    '命宫', '兄弟', '夫妻', '子女', '财帛', '疾厄',
    '迁移', '仆役', '官禄', '田宅', '福德', '父母'
  ];

  const PALACE_DESC = {
    '命宫': '统筹先天格局、性格底色、处事方式与整体人生重心。',
    '兄弟': '反映手足、平级伙伴、合伙人与日常资金周转关系。',
    '夫妻': '反映感情观、伴侣特质、婚姻互动模式与亲密关系节奏。',
    '子女': '反映子嗣缘分、创意输出、教学下属及晚辈缘。',
    '财帛': '反映赚钱方式、现金流渠道、消费习惯与财务起伏。',
    '疾厄': '反映体质倾向、精力分配、压力出口与作息调养要点。',
    '迁移': '反映外出发展、旅行异地机遇、人际第一印象与社交场。',
    '仆役': '反映朋友交际、团队协作、客户关系与贵人/阻力来源。',
    '官禄': '反映事业路径、工作态度、职涯发展模式与执行风格。',
    '田宅': '反映居家环境、不动产缘分、资产沉淀与家庭根基。',
    '福德': '反映内在心态、精神享受、安全感来源与长期福气积淀。',
    '父母': '反映长辈缘分、上司贵人、学业文书及早年家庭环境。'
  };

  const STAR_DESC = {
    '紫微': '帝座星，重格局与统筹，喜百官朝拱，主稳重自尊与领导气场。',
    '天机': '智慧之星，思维敏捷、善于策划应变，重分析与灵活布局。',
    '太阳': '光明贵显之星，重奉献、名望与外向社交，宜照耀广众。',
    '武曲': '正财之星，务实果断、执行力强，重财务效率与实际成果。',
    '天同': '福德之星，温和包容、重生活质感与人情温度，顺势协调。',
    '廉贞': '次桃花亦主次囚，聪明自律且情感浓烈，重原则与事业野心。',
    '天府': '令星与财库，稳健厚重、擅守成与资源整合，忌空耗折损。',
    '太阴': '财星与田宅主，细腻内敛、重情绪安全感与长远积累。',
    '贪狼': '第一桃花兼欲望星，多才多艺、善于交际与开拓新机会。',
    '巨门': '暗星主口才与思辨，洞察力强、重证据与表达，宜化疑为明。',
    '天相': '印星主辅佐协调，讲求公平礼节、重契约形象与人际平衡。',
    '天梁': '荫星主庇护解厄，沉稳持重、富正义感与长辈缘分。',
    '七杀': '将星主肃杀开创，果敢独立、抗压性强，先破后立。',
    '破军': '耗星主先破后成，求变突破、敢闯新局，喜创新与重构。',
    '左辅': '善辅星，主平级助力、实务配合与贵人援手。',
    '右弼': '善辅星，主柔性协调、异路机会与幕后支持。',
    '文昌': '科甲星，重正统学业、条理文书与契约逻辑。',
    '文曲': '才艺星，重口才表达、灵感审美与随机应变。',
    '禄存': '稳财之星，主蓄积保守、逢凶缓和，夹羊陀需防固执。',
    '天马': '驿马星，主走动变迁、外出求财与奔波机遇。',
    '天魁': '阳贵星，主显性贵人、长辈提携与明处机会。',
    '天钺': '阴贵星，主隐性贵人、关键解围与暗处助力。',
    '擎羊': '刑煞星，主直率果决、行动力强，亦防锋芒过露。',
    '陀罗': '忌煞星，主耐心磨砺、反复斟酌，亦防拖延纠结。',
    '火星': '暴烈煞星，主爆发力与快节奏，亦防急躁波动。',
    '铃星': '阴火煞星，主沉稳筹谋与持久韧性，亦防内耗。',
    '地空': '空劫星，重灵感与跳脱常规，宜防财务空耗与虚想。',
    '地劫': '空劫星，重破框架创新，宜守现金流并务实落地。'
  };

  const NAYIN_30 = [
    '海中金', '炉中火', '大林木', '路旁土', '剑锋金', '山头火',
    '涧下水', '城头土', '白蜡金', '杨柳木', '泉中水', '屋上土',
    '霹雳火', '松柏木', '长流水', '沙中金', '山下火', '平地木',
    '壁上土', '金箔金', '覆灯火', '天河水', '大驿土', '钗钏金',
    '桑柘木', '大溪水', '沙中土', '天上火', '石榴木', '大海水'
  ];
  const ELEM_TO_BUREAU = { '水': 2, '木': 3, '金': 4, '土': 5, '火': 6 };
  const BUREAU_NAME = { 2: '水二局', 3: '木三局', 4: '金四局', 5: '土五局', 6: '火六局' };

  const WUHU_START = [2, 4, 6, 8, 0, 2, 4, 6, 8, 0];
  const LUCUN_POS = [2, 3, 5, 6, 5, 6, 8, 9, 11, 0];
  const TIANKUI_POS = [1, 0, 11, 11, 1, 0, 1, 6, 3, 3];
  const TIANYUE_POS = [7, 8, 9, 9, 7, 8, 7, 2, 5, 5];

  const SIHUA_TABLE = {
    0: { '廉贞': '禄', '破军': '权', '武曲': '科', '太阳': '忌' },
    1: { '天机': '禄', '天梁': '权', '紫微': '科', '太阴': '忌' },
    2: { '天同': '禄', '天机': '权', '文昌': '科', '廉贞': '忌' },
    3: { '太阴': '禄', '天同': '权', '天机': '科', '巨门': '忌' },
    4: { '贪狼': '禄', '太阴': '权', '右弼': '科', '天机': '忌' },
    5: { '武曲': '禄', '贪狼': '权', '天梁': '科', '文曲': '忌' },
    6: { '太阳': '禄', '武曲': '权', '太阴': '科', '天同': '忌' },
    7: { '巨门': '禄', '太阳': '权', '文曲': '科', '文昌': '忌' },
    8: { '天梁': '禄', '紫微': '权', '左辅': '科', '武曲': '忌' },
    9: { '破军': '禄', '巨门': '权', '太阴': '科', '贪狼': '忌' }
  };

  const SIHUA_NOTE = {
    '禄': '化禄：主机会、资源顺流与收获缘分。',
    '权': '化权：主掌控力、主动推进与责任担当。',
    '科': '化科：主名望文书、贵人解围与稳健声誉。',
    '忌': '化忌：主关注焦点、执着耗费与需重点核对之处。'
  };

  const MINGZHU_MAP = ['贪狼', '巨门', '禄存', '文曲', '廉贞', '武曲', '破军', '武曲', '廉贞', '文曲', '禄存', '巨门'];
  const SHENZHU_MAP = ['火星', '天相', '天梁', '天同', '文昌', '天机', '火星', '天相', '天梁', '天同', '文昌', '天机'];

  const MONTH_MAP = {
    '正月': 1, '二月': 2, '三月': 3, '四月': 4, '五月': 5, '六月': 6,
    '七月': 7, '八月': 8, '九月': 9, '十月': 10, '十一月': 11, '冬月': 11, '十二月': 12, '腊月': 12
  };
  const LUNAR_DAYS = [
    '', '初一', '初二', '初三', '初四', '初五', '初六', '初七', '初八', '初九', '初十',
    '十一', '十二', '十三', '十四', '十五', '十六', '十七', '十八', '十九', '二十',
    '廿一', '廿二', '廿三', '廿四', '廿五', '廿六', '廿七', '廿八', '廿九', '三十'
  ];

  // v13.42: Standard 1900-2100 Lunar Calendar Lookup Table (timezone-proof)
  const ZW_LUNAR_INFO = [
    0x04bd8,0x04ae0,0x0a570,0x054d5,0x0d260,0x0d950,0x16554,0x056a0,0x09ad0,0x055d2,
    0x04ae0,0x0a5b6,0x0a4d0,0x0d250,0x1d255,0x0b540,0x0d6a0,0x0ada2,0x095b0,0x14977,
    0x04970,0x0a4b0,0x0b4b5,0x06a50,0x06d40,0x1ab54,0x02b60,0x09570,0x052f2,0x04970,
    0x06566,0x0d4a0,0x0ea50,0x06e95,0x05ad0,0x02b60,0x186e3,0x092e0,0x1c8d7,0x0c950,
    0x0d4a0,0x1d8a6,0x0b550,0x056a0,0x1a5b4,0x025d0,0x092d0,0x0d2b2,0x0a950,0x0b557,
    0x06ca0,0x0b550,0x15355,0x04da0,0x0a5b0,0x14573,0x052b0,0x0a9a8,0x0e950,0x06aa0,
    0x0aea6,0x0ab50,0x04b60,0x0aae4,0x0a570,0x05260,0x0f263,0x0d950,0x05b57,0x056a0,
    0x096d0,0x04dd5,0x04ad0,0x0a4d0,0x0d4d4,0x0d250,0x0d558,0x0b540,0x0b6a0,0x195a6,
    0x095b0,0x049b0,0x0a974,0x0a4b0,0x0b27a,0x06a50,0x06d40,0x0af46,0x0ab60,0x09570,
    0x04af5,0x04970,0x064b0,0x074a3,0x0ea50,0x06b58,0x055c0,0x0ab60,0x096d5,0x092e0,
    0x0c960,0x0d954,0x0d4a0,0x0da50,0x07552,0x056a0,0x0abb7,0x025d0,0x092d0,0x0cab5,
    0x0a950,0x0b4a0,0x0baa4,0x0ad50,0x055d9,0x04ba0,0x0a5b0,0x15176,0x052b0,0x0a930,
    0x07954,0x06aa0,0x0ad50,0x05b52,0x04b60,0x0a6e6,0x0a4e0,0x0d260,0x0ea65,0x0d530,
    0x05aa0,0x076a3,0x096d0,0x04afb,0x04ad0,0x0a4d0,0x1d0b6,0x0d250,0x0d520,0x0dd45,
    0x0b5a0,0x056d0,0x055b2,0x049b0,0x0a577,0x0a4b0,0x0aa50,0x1b255,0x06d20,0x0ada0,
    0x14b63,0x09370,0x049f8,0x04970,0x064b0,0x168a6,0x0ea50,0x06b20,0x1a6c4,0x0aae0,
    0x0a2e0,0x0d2e3,0x0c960,0x0d557,0x0d4a0,0x0da50,0x05d55,0x056a0,0x0a6d0,0x055d4,
    0x052d0,0x0a9b8,0x0a950,0x0b4a0,0x0b6a6,0x0ad50,0x055a0,0x0aba4,0x0a5b0,0x052b0,
    0x0b273,0x06930,0x07337,0x06aa0,0x0ad50,0x14b55,0x04b60,0x0a570,0x054e4,0x0d160,
    0x0e968,0x0d520,0x0daa0,0x16aa6,0x056d0,0x04ae0,0x0a9d4,0x0a2d0,0x0d150,0x0f252,
    0x0d520
  ];
  const ZW_MONTH_NAMES = ['', '正月', '二月', '三月', '四月', '五月', '六月', '七月', '八月', '九月', '十月', '冬月', '腊月'];
  const ZW_BASE_UTC = Date.UTC(1900, 0, 31);
  function _zwLeapMonth(y) { return ZW_LUNAR_INFO[y - 1900] & 0xf; }
  function _zwLeapDays(y) { return _zwLeapMonth(y) ? ((ZW_LUNAR_INFO[y - 1900] & 0x10000) ? 30 : 29) : 0; }
  function _zwMonthDays(y, m) { return (ZW_LUNAR_INFO[y - 1900] & (0x10000 >> m)) ? 30 : 29; }
  function _zwYearDays(y) {
    let total = 348;
    const info = ZW_LUNAR_INFO[y - 1900];
    for (let i = 0x8000; i > 0x8; i >>= 1) { if (info & i) total += 1; }
    return total + _zwLeapDays(y);
  }

  function solarToLunar(year, month, day) {
    let offset = Math.round((Date.UTC(year, month - 1, day) - ZW_BASE_UTC) / 86400000);
    if (offset < 0) offset = 0;
    let lYear = 1900;
    while (lYear < 2100) {
      const yDays = _zwYearDays(lYear);
      if (offset < yDays) break;
      offset -= yDays;
      lYear += 1;
    }
    const leap = _zwLeapMonth(lYear);
    let isLeap = false;
    let mNum = 1;
    for (let step = 1; step <= 13; step++) {
      let mDays;
      if (leap > 0 && step === leap + 1) {
        isLeap = true;
        mNum = leap;
        mDays = _zwLeapDays(lYear);
      } else if (leap > 0 && step > leap + 1) {
        isLeap = false;
        mNum = step - 1;
        mDays = _zwMonthDays(lYear, mNum);
      } else {
        isLeap = false;
        mNum = step;
        mDays = _zwMonthDays(lYear, mNum);
      }
      if (offset < mDays) break;
      offset -= mDays;
    }
    const dayNum = offset + 1;
    const yIdx = ((lYear - 4) % 60 + 60) % 60;
    const yStem = yIdx % 10;
    const yBranch = yIdx % 12;
    const monthText = (isLeap ? '闰' : '') + (ZW_MONTH_NAMES[mNum] || `${mNum}月`);
    return {
      lYear,
      yStem,
      yBranch,
      yearGZ: STEMS[yStem] + BRANCHES[yBranch],
      zodiac: ZODIAC[yBranch],
      monthText,
      mNum,
      isLeap,
      dayNum,
      dayText: LUNAR_DAYS[dayNum] || String(dayNum),
      yearName: STEMS[yStem] + BRANCHES[yBranch]
    };
  }

  function gzIndex(stem, branch) {
    return ((6 * stem - 5 * branch) % 60 + 60) % 60;
  }

  function getZiweiPos(bureau, lunarDay) {
    if (lunarDay % bureau === 0) {
      const q = lunarDay / bureau;
      return (2 + q - 1) % 12;
    }
    const rem = lunarDay % bureau;
    const add = bureau - rem;
    const q = (lunarDay + add) / bureau;
    const base = (2 + q - 1) % 12;
    return add % 2 === 1 ? (base - add + 12) % 12 : (base + add) % 12;
  }

  function tianmaPos(yBranch) {
    const r = yBranch % 4;
    if (r === 2) return 8;  // 寅午戌 -> 申
    if (r === 0) return 2;  // 申子辰 -> 寅
    if (r === 1) return 11; // 巳酉丑 -> 亥
    return 5;               // 亥卯未 -> 巳
  }

  function huoStart(yBranch) {
    const r = yBranch % 4;
    if (r === 2) return 1; // 寅午戌 -> 丑
    if (r === 0) return 2; // 申子辰 -> 寅
    if (r === 1) return 3; // 巳酉丑 -> 卯
    return 9;              // 亥卯未 -> 酉
  }

  function lingStart(yBranch) {
    const r = yBranch % 4;
    return r === 2 ? 3 : 10; // 寅午戌 -> 卯, 其余 -> 戌
  }

  function getSunSign(month, day) {
    const md = month * 100 + day;
    if (md >= 321 && md <= 419) return '白羊座';
    if (md >= 420 && md <= 520) return '金牛座';
    if (md >= 521 && md <= 621) return '双子座';
    if (md >= 622 && md <= 722) return '巨蟹座';
    if (md >= 723 && md <= 822) return '狮子座';
    if (md >= 823 && md <= 922) return '处女座';
    if (md >= 923 && md <= 1023) return '天秤座';
    if (md >= 1024 && md <= 1122) return '天蝎座';
    if (md >= 1123 && md <= 1221) return '射手座';
    if (md >= 1222 || md <= 119) return '摩羯座';
    if (md >= 120 && md <= 218) return '水瓶座';
    return '双鱼座';
  }

  /**
   * 排盘主入口
   * @param {Object} opts { year, month(1-12), day(1-31), hourIdx(0-12; 12为晚子时按次日排), gender('male'|'female'), leapRule('curr'|'next'|'half'), currentYear }
   */
  function generateChart(opts) {
    const year = Number(opts.year) || 2000;
    const month = Math.max(1, Math.min(12, Number(opts.month) || 1));
    const maxD = new Date(year, month, 0).getDate();
    const day = Math.max(1, Math.min(maxD, Number(opts.day) || 1));
    const rawHourIdx = Number(opts.hourIdx) || 0;
    const isLateZi = rawHourIdx === 12;
    const hourIdx = isLateZi ? 0 : Math.max(0, Math.min(11, rawHourIdx));
    const gender = opts.gender === 'female' ? 'female' : 'male';
    const leapRule = opts.leapRule || 'half';
    const refYear = Number(opts.currentYear) || new Date().getFullYear();

    // 晚子时（23:00-23:59）按传统换日处理
    const baseDate = new Date(year, month - 1, day + (isLateZi ? 1 : 0), 12, 0, 0);
    const lunar = solarToLunar(baseDate.getFullYear(), baseDate.getMonth() + 1, baseDate.getDate());

    // 闰月折算规则
    let calcMonth = lunar.mNum;
    if (lunar.isLeap) {
      if (leapRule === 'next' || (leapRule === 'half' && lunar.dayNum > 15)) {
        calcMonth = (lunar.mNum % 12) + 1;
      }
    }

    const mingIdx = (2 + (calcMonth - 1) - hourIdx + 12) % 12;
    const shenIdx = (2 + (calcMonth - 1) + hourIdx) % 12;

    // 十二宫数据
    const palaces = new Array(12);
    for (let b = 0; b < 12; b++) {
      const offsetFromYin = (b - 2 + 12) % 12;
      const stem = (WUHU_START[lunar.yStem] + offsetFromYin) % 10;
      const palOffset = (mingIdx - b + 12) % 12;
      palaces[b] = {
        branchIdx: b,
        branch: BRANCHES[b],
        stemIdx: stem,
        stem: STEMS[stem],
        gz: STEMS[stem] + BRANCHES[b],
        name: PALACE_NAMES[palOffset],
        isMing: b === mingIdx,
        isShen: b === shenIdx,
        majors: [],
        aux: [],
        sha: [],
        sihuaList: [],
        daxian: ''
      };
    }

    // 五行局（以命宫干支纳音定局）
    const mingGz = gzIndex(palaces[mingIdx].stemIdx, mingIdx);
    const mingNayin = NAYIN_30[Math.floor(mingGz / 2)];
    const bureau = ELEM_TO_BUREAU[mingNayin.slice(-1)] || 2;
    const bureauName = BUREAU_NAME[bureau];

    // 四化表（按生年干）
    const sihuaMap = SIHUA_TABLE[lunar.yStem] || {};
    function pushStar(branchIdx, name, group) {
      const sh = sihuaMap[name] || '';
      const obj = { name, group, sihua: sh };
      if (group === 'major') palaces[branchIdx].majors.push(obj);
      else if (group === 'aux') palaces[branchIdx].aux.push(obj);
      else palaces[branchIdx].sha.push(obj);
      if (sh) palaces[branchIdx].sihuaList.push({ star: name, hua: sh });
    }

    // 紫微星系（逆行）
    const zw = getZiweiPos(bureau, lunar.dayNum);
    pushStar(zw, '紫微', 'major');
    pushStar((zw - 1 + 12) % 12, '天机', 'major');
    pushStar((zw - 3 + 12) % 12, '太阳', 'major');
    pushStar((zw - 4 + 12) % 12, '武曲', 'major');
    pushStar((zw - 5 + 12) % 12, '天同', 'major');
    pushStar((zw - 8 + 12) % 12, '廉贞', 'major');

    // 天府星系（顺行）
    const tf = (4 - zw + 12) % 12;
    pushStar(tf, '天府', 'major');
    pushStar((tf + 1) % 12, '太阴', 'major');
    pushStar((tf + 2) % 12, '贪狼', 'major');
    pushStar((tf + 3) % 12, '巨门', 'major');
    pushStar((tf + 4) % 12, '天相', 'major');
    pushStar((tf + 5) % 12, '天梁', 'major');
    pushStar((tf + 6) % 12, '七杀', 'major');
    pushStar((tf + 10) % 12, '破军', 'major');

    // 辅曜
    pushStar((4 + calcMonth - 1) % 12, '左辅', 'aux');
    pushStar((10 - (calcMonth - 1) + 12) % 12, '右弼', 'aux');
    pushStar((10 - hourIdx + 12) % 12, '文昌', 'aux');
    pushStar((4 + hourIdx) % 12, '文曲', 'aux');
    const lu = LUCUN_POS[lunar.yStem];
    pushStar(lu, '禄存', 'aux');
    pushStar(tianmaPos(lunar.yBranch), '天马', 'aux');
    pushStar(TIANKUI_POS[lunar.yStem], '天魁', 'aux');
    pushStar(TIANYUE_POS[lunar.yStem], '天钺', 'aux');

    // 煞曜
    pushStar((lu + 1) % 12, '擎羊', 'sha');
    pushStar((lu - 1 + 12) % 12, '陀罗', 'sha');
    pushStar((huoStart(lunar.yBranch) + hourIdx) % 12, '火星', 'sha');
    pushStar((lingStart(lunar.yBranch) + hourIdx) % 12, '铃星', 'sha');
    pushStar((11 - hourIdx + 12) % 12, '地空', 'sha');
    pushStar((11 + hourIdx) % 12, '地劫', 'sha');

    // 大限（阳男阴女顺行，阴男阳女逆行）
    const isYangYear = lunar.yStem % 2 === 0;
    const isMale = gender === 'male';
    const isCW = (isYangYear && isMale) || (!isYangYear && !isMale);
    const dir = isCW ? 1 : -1;
    const nominalAge = refYear - lunar.lYear + 1;
    let activeDaxianIdx = mingIdx;
    for (let k = 0; k < 12; k++) {
      const b = (mingIdx + dir * k + 12) % 12;
      const start = bureau + k * 10;
      const end = start + 9;
      palaces[b].daxian = start + '-' + end;
      palaces[b].dxStart = start;
      palaces[b].dxEnd = end;
      if (nominalAge >= start && nominalAge <= end) {
        palaces[b].isActiveDaxian = true;
        activeDaxianIdx = b;
      }
    }

    // 流年命宫（以公历参考年的干支地支定位）
    const liuNianIdx = ((refYear - 4) % 60 + 60) % 60 % 12;
    const liuNianStemIdx = ((refYear - 4) % 60 + 60) % 60 % 10;
    palaces[liuNianIdx].isLiuNian = true;

    const mingMajorText = palaces[mingIdx].majors.length
      ? palaces[mingIdx].majors.map(s => s.name + (s.sihua ? '化' + s.sihua : '')).join('、')
      : '无主星（借对宫 ' + palaces[(mingIdx + 6) % 12].branch + ' 宫主星参看）';

    const sihuaSummary = ['禄', '权', '科', '忌'].map(h => {
      const found = Object.entries(sihuaMap).find(kv => kv[1] === h);
      if (!found) return null;
      const starName = found[0];
      const pal = palaces.find(p =>
        p.majors.some(s => s.name === starName) || p.aux.some(s => s.name === starName)
      );
      return { hua: h, star: starName, palace: pal ? pal.name : '', branch: pal ? pal.branch : '' };
    }).filter(Boolean);

    return {
      input: { year, month, day, hourIdx: rawHourIdx, hourLabel: HOUR_LABELS[rawHourIdx], gender, leapRule, refYear },
      lunar,
      yinyang: (isYangYear ? '阳' : '阴') + (isMale ? '男' : '女'),
      sunSign: getSunSign(month, day),
      bureau,
      bureauName,
      mingNayin,
      mingIdx,
      shenIdx,
      mingBranch: BRANCHES[mingIdx],
      shenBranch: BRANCHES[shenIdx],
      shenPalaceName: palaces[shenIdx].name,
      mingZhu: MINGZHU_MAP[mingIdx],
      shenZhu: SHENZHU_MAP[lunar.yBranch],
      isCW,
      nominalAge,
      activeDaxianPalace: palaces[activeDaxianIdx],
      liuNianGZ: STEMS[liuNianStemIdx] + BRANCHES[liuNianIdx],
      liuNianPalace: palaces[liuNianIdx],
      mingMajorText,
      sihuaSummary,
      palaces,
      isLateZi
    };
  }

  global.ZiweiEngine = {
    HOUR_LABELS,
    BRANCHES,
    STEMS,
    PALACE_DESC,
    STAR_DESC,
    SIHUA_NOTE,
    generateChart,
    solarToLunar
  };
})(window);

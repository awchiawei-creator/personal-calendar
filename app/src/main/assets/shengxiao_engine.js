/* 十二生肖运势离线推演引擎（基于地支六合/三合/六冲/相害/相刑 + 确定性种子） */
(function (global) {
  'use strict';

  const ZODIACS = [
    { id: 'rat',     name: '鼠', branch: '子', bIdx: 0,  elem: '水', years: '1984 / 1996 / 2008 / 2020', icon: '🐭', sanhe: [4, 8],  liuhe: 1,  chong: 6,  hai: 7,  xing: 3 },
    { id: 'ox',      name: '牛', branch: '丑', bIdx: 1,  elem: '土', years: '1985 / 1997 / 2009 / 2021', icon: '🐮', sanhe: [5, 9],  liuhe: 0,  chong: 7,  hai: 6,  xing: 10 },
    { id: 'tiger',   name: '虎', branch: '寅', bIdx: 2,  elem: '木', years: '1986 / 1998 / 2010 / 2022', icon: '🐯', sanhe: [6, 10], liuhe: 11, chong: 8,  hai: 5,  xing: 5 },
    { id: 'rabbit',  name: '兔', branch: '卯', bIdx: 3,  elem: '木', years: '1987 / 1999 / 2011 / 2023', icon: '🐰', sanhe: [7, 11], liuhe: 10, chong: 9,  hai: 4,  xing: 0 },
    { id: 'dragon',  name: '龙', branch: '辰', bIdx: 4,  elem: '土', years: '1988 / 2000 / 2012 / 2024', icon: '🐲', sanhe: [0, 8],  liuhe: 9,  chong: 10, hai: 3,  xing: 4 },
    { id: 'snake',   name: '蛇', branch: '巳', bIdx: 5,  elem: '火', years: '1989 / 2001 / 2013 / 2025', icon: '🐍', sanhe: [1, 9],  liuhe: 8,  chong: 11, hai: 2,  xing: 8 },
    { id: 'horse',   name: '马', branch: '午', bIdx: 6,  elem: '火', years: '1990 / 2002 / 2014 / 2026', icon: '🐴', sanhe: [2, 10], liuhe: 7,  chong: 0,  hai: 1,  xing: 6 },
    { id: 'goat',    name: '羊', branch: '未', bIdx: 7,  elem: '土', years: '1991 / 2003 / 2015 / 2027', icon: '🐑', sanhe: [3, 11], liuhe: 6,  chong: 1,  hai: 0,  xing: 1 },
    { id: 'monkey',  name: '猴', branch: '申', bIdx: 8,  elem: '金', years: '1992 / 2004 / 2016 / 2028', icon: '🐵', sanhe: [0, 4],  liuhe: 5,  chong: 2,  hai: 11, xing: 2 },
    { id: 'rooster', name: '鸡', branch: '酉', bIdx: 9,  elem: '金', years: '1993 / 2005 / 2017 / 2029', icon: '🐔', sanhe: [1, 5],  liuhe: 4,  chong: 3,  hai: 10, xing: 9 },
    { id: 'dog',     name: '狗', branch: '戌', bIdx: 10, elem: '土', years: '1994 / 2006 / 2018 / 2030', icon: '🐶', sanhe: [2, 6],  liuhe: 3,  chong: 4,  hai: 9,  xing: 7 },
    { id: 'pig',     name: '猪', branch: '亥', bIdx: 11, elem: '水', years: '1995 / 2007 / 2019 / 2031', icon: '🐷', sanhe: [3, 7],  liuhe: 2,  chong: 5,  hai: 8,  xing: 11 }
  ];

  const COLORS = ['天青蓝', '琥珀金', '翡翠绿', '月白', '朱砂红', '黛墨黑', '暖米色', '珊瑚橙', '浅紫'];
  const DIRS = ['正东', '东南', '正南', '西南', '正西', '西北', '正北', '东北'];

  const LOVE_POOL = {
    high: [
      '互动顺畅自然，适合主动表达关心或安排轻松的见面。',
      '沟通成本低，容易与伴侣或心仪对象达成默契共识。',
      '魅力值在线，单身者可多参与聚会或线上交流，易遇合拍之人。'
    ],
    mid: [
      '感情节奏平稳，日常多留一点耐心与倾听会更加融洽。',
      '避免在细节上反复计较，保持轻松真诚反而拉近距离。',
      '适合把精力放在共同的小目标上，关系更踏实。'
    ],
    low: [
      '情绪容易因小事起波澜，先冷静几分钟再沟通更稳妥。',
      '暂缓做重大感情决定，减少猜测与冷战，把话说开。',
      '留意语气表达，多给彼此一点空间缓冲。'
    ]
  };

  const WORK_POOL = {
    high: [
      '思路清晰、推进效率高，适合攻克积压任务或发起重要沟通。',
      '容易获得同事或客户配合，关键节点果断拍板效果更好。',
      '适合梳理复盘并展示成果，容易赢得信任与肯定。'
    ],
    mid: [
      '按部就班推进即可，先把优先级最高的两件事收尾。',
      '合作中多确认细节与时间节点，可有效减少返工。',
      '适合稳固现有进度，暂时不必急于大跨步变动。'
    ],
    low: [
      '易受临时插单或沟通偏差干扰，重要文件务必多核对一遍。',
      '遇到分歧先讲事实再谈立场，避免情绪化表态。',
      '节奏宜缓不宜急，做好备份与缓冲时间。'
    ]
  };

  const MONEY_POOL = {
    high: [
      '正财稳步向好，适合结算款项、跟进订单或梳理预算规划。',
      '商业嗅觉敏锐，但见好就收更能守住利润。',
      '有意外小收获或省钱良机，适合盘点手头资源。'
    ],
    mid: [
      '收支基本平衡，理性消费、量入为出最为安心。',
      '适合比价与定期复盘账目，小额开支注意积少成多。',
      '稳健为主，不轻信来路不明的高回报消息。'
    ],
    low: [
      '谨防冲动消费或人情破费，大额支出建议缓一缓再决定。',
      '核对账单、付款与报价细节，避免疏漏造成损失。',
      '守财为先，尽量不要借贷担保或追高尝试。'
    ]
  };

  const HEALTH_POOL = {
    high: [
      '精力充沛、状态不错，适度拉伸或散步能进一步提振精神。',
      '作息规律时恢复很快，保持水分补给与好心情。',
      '身心轻盈，适合安排户外活动或早睡养神。'
    ],
    mid: [
      '整体平稳，注意久坐后的肩颈放松与用眼休息。',
      '饮食清淡些更有精神，避免过晚进食影响睡眠。',
      '适度运动流汗，有助于释放累积的小压力。'
    ],
    low: [
      '易感疲乏，记得少熬夜、多喝温水，别硬撑连轴转。',
      '外出与通勤多留意安全，避免急躁赶路。',
      '肠胃或睡眠偏敏感，尽量规律三餐、减少刺激性饮食。'
    ]
  };

  function hashSeed(str) {
    let h = 2166136261 >>> 0;
    for (let i = 0; i < str.length; i++) {
      h ^= str.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return h >>> 0;
  }

  function mulberry32(a) {
    return function () {
      let t = a += 0x6D2B79F5;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  function getDayBranchIdx(dateObj) {
    const utc = Date.UTC(dateObj.getFullYear(), dateObj.getMonth(), dateObj.getDate());
    const base = Date.UTC(1900, 0, 31); // 1900-01-31 为甲辰日，地支索引4
    const offset = Math.round((utc - base) / 86400000);
    return ((offset + 4) % 12 + 12) % 12;
  }

  function getYearBranchIdx(year) {
    return ((year - 4) % 12 + 12) % 12;
  }

  function getRelation(zodiac, refBranchIdx, periodLabel) {
    if (zodiac.bIdx === refBranchIdx) {
      return { tag: `值${periodLabel}·本命`, tone: 'neutral', bonus: 2, desc: `与当${periodLabel}地支同气，存在感强，宜稳中求进。` };
    }
    if (zodiac.liuhe === refBranchIdx) {
      return { tag: `六合贵${periodLabel}`, tone: 'good', bonus: 14, desc: `地支六合相助，人缘与合作运佳，做事事半功倍。` };
    }
    if (zodiac.sanhe.includes(refBranchIdx)) {
      return { tag: `三合吉${periodLabel}`, tone: 'good', bonus: 10, desc: `地支三合聚气，适合推进计划、结识贵人与协作。` };
    }
    if (zodiac.chong === refBranchIdx) {
      return { tag: `六冲慎行`, tone: 'warn', bonus: -12, desc: `地支相冲波动较大，宜多留余地、少争执、缓做重大决定。` };
    }
    if (zodiac.hai === refBranchIdx) {
      return { tag: `相害防细节`, tone: 'warn', bonus: -7, desc: `易有小误会或节奏打乱，沟通与账目核对多一分细心。` };
    }
    if (zodiac.xing === refBranchIdx) {
      return { tag: `相刑宜克制`, tone: 'warn', bonus: -5, desc: `情绪与压力略显紧绷，放慢语速、保持弹性更顺遂。` };
    }
    return { tag: `平和稳健`, tone: 'neutral', bonus: 4, desc: `气场平和顺畅，按既定计划稳步推进即可。` };
  }

  function clamp(v, lo, hi) {
    return Math.max(lo, Math.min(hi, Math.round(v)));
  }

  function pickTier(score, pool, rng) {
    const arr = score >= 78 ? pool.high : (score >= 60 ? pool.mid : pool.low);
    return arr[Math.floor(rng() * arr.length)];
  }

  function getZodiacById(id) {
    return ZODIACS.find(z => z.id === id) || ZODIACS[0];
  }

  function getZodiacByYear(year) {
    return ZODIACS[getYearBranchIdx(year)];
  }

  function getFortune(zodiacId, period, dateObj) {
    const z = getZodiacById(zodiacId);
    const d = dateObj instanceof Date ? dateObj : new Date();
    const y = d.getFullYear();
    const m = d.getMonth() + 1;
    const day = d.getDate();

    let periodKey = `${y}-${m}-${day}`;
    let periodLabel = '日';
    let refBranch = getDayBranchIdx(d);

    if (period === 'week') {
      const jan1 = new Date(y, 0, 1);
      const wk = Math.ceil((((d - jan1) / 86400000) + jan1.getDay() + 1) / 7);
      periodKey = `${y}-W${wk}`;
      periodLabel = '周';
      refBranch = (getDayBranchIdx(new Date(y, m - 1, day - d.getDay())) + 2) % 12;
    } else if (period === 'month') {
      periodKey = `${y}-M${m}`;
      periodLabel = '月';
      refBranch = (m + 1) % 12;
    } else if (period === 'year') {
      periodKey = `${y}`;
      periodLabel = '年';
      refBranch = getYearBranchIdx(y);
    }

    const rel = getRelation(z, refBranch, periodLabel);
    const rng = mulberry32(hashSeed(`shengxiao|${z.id}|${period}|${periodKey}`));

    const base = 70 + rel.bonus + (rng() * 14 - 7);
    const overall = clamp(base, 48, 96);
    const work = clamp(overall + (rng() * 18 - 9), 46, 98);
    const money = clamp(overall + (rng() * 18 - 9), 45, 97);
    const love = clamp(overall + (rng() * 20 - 10), 46, 98);
    const health = clamp(overall + (rng() * 16 - 8), 52, 98);

    const allyIdx = z.liuhe;
    const clashIdx = z.chong;
    const luckyColor = COLORS[Math.floor(rng() * COLORS.length)];
    const luckyNumA = Math.floor(rng() * 9) + 1;
    let luckyNumB = Math.floor(rng() * 9) + 1;
    if (luckyNumB === luckyNumA) luckyNumB = (luckyNumB % 9) + 1;
    const luckyDir = DIRS[Math.floor(rng() * DIRS.length)];

    const stars = overall >= 86 ? '★★★★★' : (overall >= 76 ? '★★★★☆' : (overall >= 64 ? '★★★☆☆' : '★★☆☆☆'));

    return {
      zodiac: z,
      period,
      periodKey,
      relation: rel,
      overall,
      stars,
      scores: { overall, work, money, love, health },
      summary: rel.desc,
      texts: {
        work: pickTier(work, WORK_POOL, rng),
        money: pickTier(money, MONEY_POOL, rng),
        love: pickTier(love, LOVE_POOL, rng),
        health: pickTier(health, HEALTH_POOL, rng)
      },
      lucky: {
        color: luckyColor,
        numbers: `${Math.min(luckyNumA, luckyNumB)}、${Math.max(luckyNumA, luckyNumB)}`,
        direction: luckyDir,
        ally: ZODIACS[allyIdx].name,
        clash: ZODIACS[clashIdx].name
      }
    };
  }

  global.ShengxiaoEngine = {
    ZODIACS,
    getZodiacById,
    getZodiacByYear,
    getFortune
  };
})(typeof window !== 'undefined' ? window : globalThis);

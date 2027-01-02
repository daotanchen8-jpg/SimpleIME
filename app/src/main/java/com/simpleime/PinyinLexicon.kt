package com.simpleime

/**
 * Offline T9 Pinyin seed lexicon.
 *
 * Each entry stores untoned Pinyin followed by its Chinese candidate.
 * Pinyin letters are converted to the standard phone keypad groups:
 * ABC=2, DEF=3, GHI=4, JKL=5, MNO=6, PQRS=7, TUV=8, WXYZ=9.
 */
object PinyinLexicon {
    private val keypad = mapOf(
        'a' to '2', 'b' to '2', 'c' to '2',
        'd' to '3', 'e' to '3', 'f' to '3',
        'g' to '4', 'h' to '4', 'i' to '4',
        'j' to '5', 'k' to '5', 'l' to '5',
        'm' to '6', 'n' to '6', 'o' to '6',
        'p' to '7', 'q' to '7', 'r' to '7', 's' to '7',
        't' to '8', 'u' to '8', 'v' to '8',
        'w' to '9', 'x' to '9', 'y' to '9', 'z' to '9'
    )

    private val words = listOf(
        "a" to "啊", "ai" to "爱", "an" to "安", "ba" to "把",
        "bai" to "白", "ban" to "办", "bao" to "包", "bao" to "报", "bei" to "被",
        "ben" to "本", "bi" to "比", "bian" to "便", "bie" to "别",
        "bu" to "不", "cai" to "才", "can" to "餐", "cao" to "草",
        "cha" to "查", "chang" to "常", "cheng" to "成", "chi" to "吃",
        "chong" to "重", "chu" to "出", "chuan" to "传", "ci" to "次",
        "cong" to "从", "cuo" to "错", "da" to "大", "dai" to "带",
        "dan" to "但", "dao" to "到", "de" to "的", "deng" to "等",
        "di" to "地", "dian" to "点", "dong" to "动", "du" to "读",
        "duo" to "多", "e" to "额", "er" to "二", "fa" to "发",
        "fan" to "饭", "fang" to "方", "fei" to "非", "fen" to "分",
        "fu" to "服", "gai" to "该", "gan" to "干", "gao" to "高",
        "ge" to "个", "gen" to "跟", "gong" to "工", "gou" to "够",
        "gu" to "古", "guan" to "关", "guo" to "国", "hai" to "还",
        "han" to "汉", "hao" to "好", "he" to "和", "hei" to "黑",
        "hen" to "很", "hong" to "红", "hou" to "后", "hu" to "湖",
        "hua" to "话", "hua" to "花", "huan" to "欢", "hui" to "会", "hun" to "婚",
        "huo" to "或", "ji" to "机", "jia" to "家", "jian" to "见",
        "jiang" to "将", "jiao" to "教", "jie" to "接", "jin" to "今",
        "jing" to "经", "jiu" to "就", "ju" to "据", "juan" to "卷",
        "jue" to "觉", "jun" to "军", "ka" to "卡", "kai" to "开",
        "kan" to "看", "ke" to "可", "kong" to "空", "kou" to "口",
        "ku" to "苦", "kuai" to "快", "kuan" to "宽", "lai" to "来",
        "lan" to "蓝", "lao" to "老", "le" to "了", "lei" to "累",
        "li" to "里", "lian" to "连", "liang" to "两", "liao" to "聊",
        "lie" to "列", "lin" to "林", "ling" to "零", "liu" to "六",
        "long" to "龙", "lou" to "楼", "lu" to "路", "lv" to "绿",
        "ma" to "吗", "mai" to "买", "man" to "慢", "mao" to "猫",
        "mei" to "没", "men" to "们", "mi" to "米", "mian" to "面",
        "ming" to "明", "mo" to "摸", "mu" to "目", "na" to "那",
        "nai" to "奶", "nan" to "南", "nao" to "脑", "ne" to "呢",
        "nei" to "内", "neng" to "能", "ni" to "你", "nian" to "年",
        "niang" to "娘", "nin" to "您", "ning" to "宁", "niu" to "牛",
        "nong" to "农", "nu" to "努", "nv" to "女", "nuan" to "暖",
        "o" to "哦", "ou" to "欧", "pa" to "怕", "pai" to "派",
        "pan" to "盘", "pang" to "旁", "pao" to "跑", "pei" to "陪",
        "peng" to "朋", "pi" to "批", "pian" to "片", "piao" to "票",
        "pin" to "品", "ping" to "平", "po" to "破", "pu" to "普",
        "qi" to "起", "qian" to "前", "qiang" to "强", "qiao" to "桥",
        "qie" to "切", "qin" to "亲", "qing" to "请", "qiu" to "求",
        "qu" to "去", "quan" to "全", "que" to "却", "qun" to "群",
        "ran" to "然", "rang" to "让", "rao" to "绕", "re" to "热",
        "ren" to "人", "ri" to "日", "rong" to "容", "ru" to "如",
        "ruan" to "软", "rui" to "瑞", "run" to "润", "ruo" to "若",
        "sa" to "撒", "sai" to "赛", "san" to "三", "sang" to "桑",
        "sao" to "扫", "se" to "色", "sen" to "森", "sha" to "杀",
        "shai" to "晒", "shan" to "山", "shang" to "上", "shao" to "少",
        "she" to "社", "shen" to "身", "sheng" to "生", "shi" to "是",
        "shou" to "手", "shu" to "书", "shua" to "刷", "shuai" to "帅",
        "shui" to "水", "shun" to "顺", "shuo" to "说", "si" to "四",
        "song" to "送", "su" to "苏", "suan" to "算", "sui" to "岁",
        "sun" to "孙", "suo" to "所", "ta" to "他", "tai" to "太",
        "tan" to "谈", "tang" to "堂", "tao" to "套", "te" to "特",
        "teng" to "疼", "ti" to "体", "tian" to "天", "tiao" to "条",
        "tie" to "铁", "ting" to "听", "tong" to "同", "tou" to "头",
        "tu" to "图", "tuan" to "团", "tui" to "推", "tun" to "吞",
        "tuo" to "托", "wa" to "瓦", "wai" to "外", "wan" to "万",
        "wang" to "王", "wei" to "为", "wen" to "问", "weng" to "翁",
        "wo" to "我", "wu" to "无", "xi" to "西", "xia" to "下",
        "xian" to "先", "xiang" to "想", "xiao" to "小", "xie" to "些",
        "xin" to "新", "xing" to "行", "xiong" to "雄", "xiu" to "修",
        "xu" to "需", "xuan" to "选", "xue" to "学", "xun" to "寻",
        "ya" to "呀", "yan" to "言", "yang" to "样", "yao" to "要",
        "ye" to "也", "yi" to "一", "yin" to "因", "ying" to "应",
        "yo" to "哟", "yong" to "用", "you" to "有", "yu" to "于",
        "yuan" to "元", "yue" to "月", "yun" to "云", "za" to "杂",
        "zai" to "在", "zan" to "咱", "zao" to "早", "ze" to "则",
        "zei" to "贼", "zen" to "怎", "zeng" to "增", "zha" to "扎",
        "zhai" to "摘", "zhan" to "站", "zhang" to "张", "zhao" to "找",
        "zhe" to "这", "zhen" to "真", "zheng" to "正", "zhi" to "知",
        "zhong" to "中", "zhou" to "周", "zhu" to "主", "zhua" to "抓",
        "zhuai" to "拽", "zhuan" to "专", "zhuang" to "装", "zhui" to "追",
        "zhun" to "准", "zhuo" to "桌", "zi" to "子", "zong" to "总",
        "zou" to "走", "zu" to "组", "zuan" to "钻", "zui" to "最",
        "zun" to "尊", "zuo" to "做",

        "nihao" to "你好", "women" to "我们", "nimen" to "你们",
        "tamen" to "他们", "zhongguo" to "中国", "zhongguoren" to "中国人",
        "renmin" to "人民", "gongzuo" to "工作", "xuexi" to "学习",
        "xuexiao" to "学校", "laoshi" to "老师", "tongxue" to "同学",
        "pengyou" to "朋友", "shouji" to "手机", "dianhua" to "电话",
        "shijian" to "时间", "jintian" to "今天", "mingtian" to "明天",
        "zuotian" to "昨天", "xianzai" to "现在", "yihou" to "以后",
        "zaijian" to "再见", "xiexie" to "谢谢", "duibuqi" to "对不起",
        "meiguanxi" to "没关系", "zaoshang" to "早上", "wanshang" to "晚上",
        "zhongwu" to "中午", "shangban" to "上班", "xiaban" to "下班",
        "huanying" to "欢迎", "zhidao" to "知道", "mingbai" to "明白",
        "wenti" to "问题", "banfa" to "办法", "shijie" to "世界",
        "guojia" to "国家", "chengshi" to "城市", "jiaoshi" to "教室",
        "fangjian" to "房间", "chufang" to "厨房", "kaishi" to "开始",
        "jieshu" to "结束", "xihuan" to "喜欢", "gaoxing" to "高兴",
        "haochi" to "好吃", "haokan" to "好看", "haoting" to "好听",
        "duoshaoqian" to "多少钱", "zenmeyang" to "怎么样",
        "weishenme" to "为什么", "shenme" to "什么", "zhege" to "这个",
        "nage" to "那个", "keyi" to "可以", "buxing" to "不行",
        "meiyou" to "没有", "keyide" to "可以的", "woxiang" to "我想",
        "nengbu" to "能不", "qingwen" to "请问", "qingchu" to "清楚",
        "mubiao" to "目标",
        "yidian" to "一点", "yixie" to "一些", "dajia" to "大家",
        "zaijia" to "在家", "huijia" to "回家", "chumen" to "出门",
        "kaiche" to "开车", "zuoche" to "坐车", "didi" to "弟弟",
        "jiejie" to "姐姐", "mama" to "妈妈", "baba" to "爸爸",
        "haizi" to "孩子", "nanhai" to "男孩", "nvhai" to "女孩",
        "shenti" to "身体", "jiankang" to "健康", "yiyuan" to "医院",
        "yaoshi" to "钥匙", "shangdian" to "商店", "chaoshi" to "超市",
        "meitian" to "每天", "yuefen" to "月份", "xingqi" to "星期",
        "xingqitian" to "星期天", "xingqiyi" to "星期一",
        "zhongwen" to "中文", "yingwen" to "英文", "shurufa" to "输入法",
        "ruanjian" to "软件", "diannao" to "电脑", "wangluo" to "网络",
        "xinxi" to "信息", "yinwei" to "因为", "suoyi" to "所以",
        "danshi" to "但是", "ruguo" to "如果", "yijing" to "已经",
        "haishi" to "还是", "ziji" to "自己", "bijiao" to "比较",
        "zhongyao" to "重要", "xuyao" to "需要", "bangzhu" to "帮助",
        "wancheng" to "完成", "jiejue" to "解决", "anquan" to "安全",
        "yonghu" to "用户", "gongneng" to "功能", "shiyong" to "使用",
        "women" to "我们", "nimen" to "你们", "tamen" to "他们",
        "wozhidao" to "我知道", "wobuzhidao" to "我不知道",
        "woxuyao" to "我需要", "wobuxuyao" to "我不需要",
        "keyibangzhu" to "可以帮助", "qingbangmang" to "请帮忙",
        "qinggeiwo" to "请给我", "geiwo" to "给我", "gein" to "给你",
        "zaijian" to "再见", "xiexie" to "谢谢", "duibuqi" to "对不起",
        "meiguanxi" to "没关系", "zaoshanghao" to "早上好",
        "wanans" to "晚安", "wanshanghao" to "晚上好",
        "wozaizheli" to "我在这里", "nizaizheli" to "你在这里",
        "shenmeshihou" to "什么时候", "zaishuo" to "再说",
        "woxiangyao" to "我想要", "woxihuan" to "我喜欢",
        "buxuyao" to "不需要", "meiwenti" to "没问题",
        "keyi" to "可以", "bukeyi" to "不可以",
        "xianzai" to "现在", "dengyixia" to "等一下",
        "qingdeng" to "请等", "manmanlai" to "慢慢来",
        "duoshaoqian" to "多少钱", "zenmequ" to "怎么去",
        "zainal" to "在哪里", "zhegeshi" to "这个是",
        "nageshi" to "那个是", "woshiyonghu" to "我是用户"
    )

    private val entries: Map<String, List<String>> = buildMap {
        words.forEach { (pinyin, hanzi) ->
            val code = pinyin.mapNotNull { keypad[it] }.joinToString("")
            if (code.isNotEmpty()) {
                val current = get(code).orEmpty()
                if (hanzi !in current) put(code, current + hanzi)
            }
        }
    }

    private val phraseEntries: Map<String, List<String>> = buildMap {
        words.filter { it.second.length > 1 }.forEach { (pinyin, hanzi) ->
            val code = pinyin.mapNotNull { keypad[it] }.joinToString("")
            if (code.isNotEmpty()) {
                val current = get(code).orEmpty()
                if (hanzi !in current) put(code, current + hanzi)
            }
        }
    }

    private val syllableEntries: Map<String, List<String>> = buildMap {
        words.filter { it.second.length == 1 }.forEach { (pinyin, hanzi) ->
            val code = pinyin.mapNotNull { keypad[it] }.joinToString("")
            if (code.isNotEmpty()) {
                val current = get(code).orEmpty()
                if (hanzi !in current) put(code, current + hanzi)
            }
        }
    }

    fun toKeypadCode(pinyin: String): String = pinyin.lowercase().mapNotNull { keypad[it] }.joinToString("")

    /**
     * Exact phrase matches rank first. Then use a bounded syllable segmentation
     * pass to compose multi-character candidates from the same numeric sequence.
     */
    fun candidates(sequence: String, importedEntries: List<DictionaryEntry> = emptyList()): List<String> {
        if (sequence.isEmpty() || sequence.any { it !in '2'..'9' }) return emptyList()

        val exact = entries[sequence].orEmpty()
        val relevantCodes = buildSet {
            for (start in sequence.indices) {
                for (end in start + 1..minOf(sequence.length, start + 12)) {
                    add(sequence.substring(start, end))
                }
            }
        }
        val importedByCode = importedEntries.asSequence()
            .filter { it.keypadCode in relevantCodes }
            .groupBy { it.keypadCode }
            .mapValues { (_, values) -> values.sortedByDescending { it.frequency }.map { it.word }.distinct() }
        val memo = mutableMapOf<Int, List<String>>()

        fun segment(offset: Int): List<String> {
            if (offset == sequence.length) return listOf("")
            memo[offset]?.let { return it }

            val results = mutableListOf<String>()
            // Prefer longer dictionary chunks so imported multi-character words
            // can combine with following syllables instead of matching only alone.
            for (end in minOf(sequence.length, offset + 12) downTo offset + 1) {
                val code = sequence.substring(offset, end)
                val chunks = (importedByCode[code].orEmpty() +
                    phraseEntries[code].orEmpty() +
                    syllableEntries[code].orEmpty()).distinct()
                if (chunks.isEmpty()) continue
                val tails = segment(end)
                for (chunk in chunks) {
                    for (tail in tails) {
                        results.add(chunk + tail)
                        if (results.size >= 40) break
                    }
                    if (results.size >= 40) break
                }
                if (results.size >= 40) break
            }
            return results.distinct().also { memo[offset] = it }
        }

        val imported = importedByCode[sequence].orEmpty()
        val phraseExact = phraseEntries[sequence].orEmpty()
        return (imported + phraseExact + exact + segment(0)).distinct().take(40)
    }
}

object Traditional {
    private val map = mapOf(
        '们' to '們', '国' to '國', '华' to '華', '为' to '為', '这' to '這',
        '来' to '來', '输' to '輸', '语' to '語', '体' to '體', '会' to '會',
        '发' to '發', '现' to '現', '时' to '時', '间' to '間', '门' to '門',
        '开' to '開', '关' to '關', '书' to '書', '车' to '車', '电' to '電',
        '爱' to '愛', '学' to '學', '习' to '習', '国' to '國', '汉' to '漢',
        '语' to '語', '马' to '馬', '鱼' to '魚', '鸟' to '鳥', '风' to '風',
        '云' to '雲', '东' to '東', '头' to '頭', '见' to '見', '听' to '聽',
        '说' to '說', '读' to '讀', '写' to '寫', '买' to '買', '卖' to '賣',
        '长' to '長', '万' to '萬', '与' to '與', '无' to '無', '后' to '後',
        '里' to '裡', '发' to '發', '钟' to '鐘', '钱' to '錢', '饭' to '飯',
        '馆' to '館', '经' to '經', '过' to '過', '还' to '還', '边' to '邊',
        '对' to '對', '错' to '錯', '问' to '問', '题' to '題', '间' to '間',
        '样' to '樣', '点' to '點', '数' to '數', '线' to '線', '网' to '網',
        '乐' to '樂', '气' to '氣', '车' to '車', '书' to '書', '画' to '畫',
        '画' to '畫', '带' to '帶', '师' to '師', '医' to '醫', '药' to '藥',
        '亲' to '親', '旧' to '舊', '变' to '變', '动' to '動', '难' to '難',
        '头' to '頭', '脸' to '臉', '万' to '萬', '尽' to '盡', '应' to '應',
        '当' to '當', '实' to '實', '现' to '現', '进' to '進', '出' to '出'
    )

    fun convert(text: String): String = text.map { map[it] ?: it }.joinToString("")
}

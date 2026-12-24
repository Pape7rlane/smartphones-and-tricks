package com.ppsr.control;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class CharacterData {
    static final String[] PATH_LABELS = {"毁灭", "巡猎", "智识", "同谐", "虚无", "存护", "丰饶", "记忆", "欢愉", "终末"};
    static final String[] PATH_VALUES = {"Destruction", "Hunt", "Erudition", "Harmony", "Nihility", "Preservation", "Abundance", "Remembrance", "Elation", "Finality"};
    static final Map<String, List<Integer>> PATHS;
    static final Map<Integer, String> NAMES;
    static final Map<Integer, String> ENGLISH_NAMES;
    static {
        Map<String, List<Integer>> paths = new LinkedHashMap<>();
        // 毁灭
        paths.put("Destruction", Arrays.asList(1008,1014,1107,1109,1205,1212,1213,1214,1221,1310,1312,1404,1408,1509,1514,8001,8002));
        // 巡猎
        paths.put("Hunt", Arrays.asList(1002,1015,1102,1112,1206,1209,1220,1223,1224,1305,1315,1504));
        // 智识
        paths.put("Erudition", Arrays.asList(1003,1013,1103,1201,1204,1302,1314,1317,1401,1405,1508,1510));
        // 同谐
        paths.put("Harmony", Arrays.asList(1009,1101,1202,1207,1215,1303,1306,1309,1313,1403,1412,1515,1602,8005,8006));
        // 虚无
        paths.put("Nihility", Arrays.asList(1004,1005,1006,1106,1108,1111,1210,1218,1225,1307,1308,1321,1406,1410,1507));
        // 存护
        paths.put("Preservation", Arrays.asList(1001,1104,1208,1304,1414,8003,8004));
        // 丰饶
        paths.put("Abundance", Arrays.asList(1105,1110,1203,1211,1217,1222,1301));
        // 记忆
        paths.put("Remembrance", Arrays.asList(1402,1407,1409,1413,1415,1512,8007,8008));
        // 欢愉
        paths.put("Elation", Arrays.asList(1501,1502,1503,1505,1506,1511,1513,8009,8010));
        // 终末
        paths.put("Finality", Arrays.asList(1601,8011,8012));
        PATHS = Collections.unmodifiableMap(paths);
        Map<Integer, String> names = new LinkedHashMap<>();
        // 毁灭
        names.put(1008, "阿兰");
        names.put(1014, "Saber");
        names.put(1107, "克拉拉");
        names.put(1109, "虎克");
        names.put(1205, "刃");
        names.put(1212, "镜流");
        names.put(1213, "丹恒•饮月");
        names.put(1214, "雪衣");
        names.put(1221, "云璃");
        names.put(1310, "流萤");
        names.put(1312, "米沙");
        names.put(1404, "万敌");
        names.put(1408, "白厄");
        names.put(1509, "吉尔伽美什");
        names.put(1514, "艾莲");
        names.put(8001, "开拓者•毁灭•穹");
        names.put(8002, "开拓者•毁灭•星");
        // 巡猎
        names.put(1002, "丹恒");
        names.put(1015, "Archer");
        names.put(1102, "希儿");
        names.put(1112, "托帕&账账");
        names.put(1206, "素裳");
        names.put(1209, "彦卿");
        names.put(1220, "飞霄");
        names.put(1223, "貊泽");
        names.put(1224, "三月七");
        names.put(1305, "真理医生");
        names.put(1315, "波提欧");
        names.put(1504, "不死途");
        // 智识
        names.put(1003, "姬子");
        names.put(1013, "黑塔");
        names.put(1103, "希露瓦");
        names.put(1201, "青雀");
        names.put(1204, "景元");
        names.put(1302, "银枝");
        names.put(1314, "翡翠");
        names.put(1317, "乱破");
        names.put(1401, "大黑塔");
        names.put(1405, "那刻夏");
        names.put(1508, "远坂凛");
        names.put(1510, "姬子•启行");
        // 同谐
        names.put(1009, "艾丝妲");
        names.put(1101, "布洛妮娅");
        names.put(1202, "停云");
        names.put(1207, "驭空");
        names.put(1215, "寒鸦");
        names.put(1303, "阮•梅");
        names.put(1306, "花火");
        names.put(1309, "知更鸟");
        names.put(1313, "星期日");
        names.put(1403, "缇宝");
        names.put(1412, "刻律德菈");
        names.put(1515, "耀嘉音");
        names.put(1602, "失乡客");
        names.put(8005, "开拓者•同谐•穹");
        names.put(8006, "开拓者•同谐•星");
        // 虚无
        names.put(1004, "瓦尔特");
        names.put(1005, "卡芙卡");
        names.put(1006, "银狼");
        names.put(1106, "佩拉");
        names.put(1108, "桑博");
        names.put(1111, "卢卡");
        names.put(1210, "桂乃芬");
        names.put(1218, "椒丘");
        names.put(1225, "忘归人");
        names.put(1307, "黑天鹅");
        names.put(1308, "黄泉");
        names.put(1321, "大丽花");
        names.put(1406, "赛飞儿");
        names.put(1410, "海瑟音");
        names.put(1507, "千冶•刃");
        // 存护
        names.put(1001, "三月七");
        names.put(1104, "杰帕德");
        names.put(1208, "符玄");
        names.put(1304, "砂金");
        names.put(1414, "丹恒•腾荒");
        names.put(8003, "开拓者•存护•穹");
        names.put(8004, "开拓者•存护•星");
        // 丰饶
        names.put(1105, "娜塔莎");
        names.put(1110, "玲可");
        names.put(1203, "罗刹");
        names.put(1211, "白露");
        names.put(1217, "藿藿");
        names.put(1222, "灵砂");
        names.put(1301, "加拉赫");
        // 记忆
        names.put(1402, "阿格莱雅");
        names.put(1407, "遐蝶");
        names.put(1409, "风堇");
        names.put(1413, "长夜月");
        names.put(1415, "昔涟");
        names.put(1512, "知更鸟•晴歌");
        names.put(8007, "开拓者•记忆•穹");
        names.put(8008, "开拓者•记忆•星");
        // 欢愉
        names.put(1501, "火花");
        names.put(1502, "爻光");
        names.put(1503, "真珠");
        names.put(1505, "绯英");
        names.put(1506, "银狼LV.999");
        names.put(1511, "星神★阿哈");
        names.put(1513, "砂金•戏浪");
        names.put(8009, "开拓者•欢愉•穹");
        names.put(8010, "开拓者•欢愉•星");
        // 终末
        names.put(1601, "流萤•末光");
        names.put(8011, "开拓者•终末•穹");
        names.put(8012, "开拓者•终末•星");
        NAMES = Collections.unmodifiableMap(names);

        // Names follow the English text map used by SRTools. Its {NICKNAME}
        // Trailblazer placeholders are expanded here by path and gender.
        Map<Integer, String> englishNames = new LinkedHashMap<>();
        englishNames.put(1008, "Arlan");
        englishNames.put(1014, "Saber");
        englishNames.put(1107, "Clara");
        englishNames.put(1109, "Hook");
        englishNames.put(1205, "Blade");
        englishNames.put(1212, "Jingliu");
        englishNames.put(1213, "Dan Heng • Imbibitor Lunae");
        englishNames.put(1214, "Xueyi");
        englishNames.put(1221, "Yunli");
        englishNames.put(1310, "Firefly");
        englishNames.put(1312, "Misha");
        englishNames.put(1404, "Mydei");
        englishNames.put(1408, "Phainon");
        englishNames.put(1509, "Gilgamesh");
        englishNames.put(1514, "Ellen Joe");
        englishNames.put(8001, "Trailblazer • Destruction • Caelus");
        englishNames.put(8002, "Trailblazer • Destruction • Stelle");

        englishNames.put(1002, "Dan Heng");
        englishNames.put(1015, "Archer");
        englishNames.put(1102, "Seele");
        englishNames.put(1112, "Topaz & Numby");
        englishNames.put(1206, "Sushang");
        englishNames.put(1209, "Yanqing");
        englishNames.put(1220, "Feixiao");
        englishNames.put(1223, "Moze");
        englishNames.put(1224, "March 7th");
        englishNames.put(1305, "Dr. Ratio");
        englishNames.put(1315, "Boothill");
        englishNames.put(1504, "Ashveil");

        englishNames.put(1003, "Himeko");
        englishNames.put(1013, "Herta");
        englishNames.put(1103, "Serval");
        englishNames.put(1201, "Qingque");
        englishNames.put(1204, "Jing Yuan");
        englishNames.put(1302, "Argenti");
        englishNames.put(1314, "Jade");
        englishNames.put(1317, "Rappa");
        englishNames.put(1401, "The Herta");
        englishNames.put(1405, "Anaxa");
        englishNames.put(1508, "Rin Tohsaka");
        englishNames.put(1510, "Himeko • Nova");

        englishNames.put(1009, "Asta");
        englishNames.put(1101, "Bronya");
        englishNames.put(1202, "Tingyun");
        englishNames.put(1207, "Yukong");
        englishNames.put(1215, "Hanya");
        englishNames.put(1303, "Ruan Mei");
        englishNames.put(1306, "Sparkle");
        englishNames.put(1309, "Robin");
        englishNames.put(1313, "Sunday");
        englishNames.put(1403, "Tribbie");
        englishNames.put(1412, "Cerydra");
        englishNames.put(1515, "Astra Yao");
        englishNames.put(1602, "Hearthlorn");
        englishNames.put(8005, "Trailblazer • Harmony • Caelus");
        englishNames.put(8006, "Trailblazer • Harmony • Stelle");

        englishNames.put(1004, "Welt");
        englishNames.put(1005, "Kafka");
        englishNames.put(1006, "Silver Wolf");
        englishNames.put(1106, "Pela");
        englishNames.put(1108, "Sampo");
        englishNames.put(1111, "Luka");
        englishNames.put(1210, "Guinaifen");
        englishNames.put(1218, "Jiaoqiu");
        englishNames.put(1225, "Fugue");
        englishNames.put(1307, "Black Swan");
        englishNames.put(1308, "Acheron");
        englishNames.put(1321, "The Dahlia");
        englishNames.put(1406, "Cipher");
        englishNames.put(1410, "Hysilens");
        englishNames.put(1507, "Mortenax Blade");

        englishNames.put(1001, "March 7th");
        englishNames.put(1104, "Gepard");
        englishNames.put(1208, "Fu Xuan");
        englishNames.put(1304, "Aventurine");
        englishNames.put(1414, "Dan Heng • Permansor Terrae");
        englishNames.put(8003, "Trailblazer • Preservation • Caelus");
        englishNames.put(8004, "Trailblazer • Preservation • Stelle");

        englishNames.put(1105, "Natasha");
        englishNames.put(1110, "Lynx");
        englishNames.put(1203, "Luocha");
        englishNames.put(1211, "Bailu");
        englishNames.put(1217, "Huohuo");
        englishNames.put(1222, "Lingsha");
        englishNames.put(1301, "Gallagher");

        englishNames.put(1402, "Aglaea");
        englishNames.put(1407, "Castorice");
        englishNames.put(1409, "Hyacine");
        englishNames.put(1413, "Evernight");
        englishNames.put(1415, "Cyrene");
        englishNames.put(1512, "Robin • Summeretto");
        englishNames.put(8007, "Trailblazer • Remembrance • Caelus");
        englishNames.put(8008, "Trailblazer • Remembrance • Stelle");

        englishNames.put(1501, "Sparxie");
        englishNames.put(1502, "Yao Guang");
        englishNames.put(1503, "Pearl");
        englishNames.put(1505, "Evanescia");
        englishNames.put(1506, "Silver Wolf LV.999");
        englishNames.put(1511, "Aeon ★ Aha");
        englishNames.put(1513, "Aventurine • Waveflair");
        englishNames.put(8009, "Trailblazer • Elation • Caelus");
        englishNames.put(8010, "Trailblazer • Elation • Stelle");
        englishNames.put(1601, "Firefly • Afterflare");
        englishNames.put(8011, "Trailblazer • Finality • Caelus");
        englishNames.put(8012, "Trailblazer • Finality • Stelle");
        ENGLISH_NAMES = Collections.unmodifiableMap(englishNames);
    }
    static String nameOf(int id) { return NAMES.get(id); }
    static String nameOf(int id, boolean english) {
        return english ? ENGLISH_NAMES.get(id) : NAMES.get(id);
    }
    static String displayNameOf(int id) {
        String name = nameOf(id);
        return name == null ? "未知角色(" + id + ")" : name;
    }

    static String pathOf(int id) {
        for (Map.Entry<String, List<Integer>> entry : PATHS.entrySet()) {
            if (entry.getValue().contains(id)) return entry.getKey();
        }
        return null;
    }

    static String pathLabelOf(String path) {
        for (int i = 0; i < PATH_VALUES.length; i++) {
            if (PATH_VALUES[i].equals(path)) return PATH_LABELS[i];
        }
        return null;
    }

    private CharacterData() {}
}

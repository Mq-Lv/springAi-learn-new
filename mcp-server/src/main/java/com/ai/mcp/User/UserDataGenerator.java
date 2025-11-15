package com.ai.mcp.User;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * ClassName: UserDataGenerator
 * Package: com.ai.mcp.User
 */
public class UserDataGenerator {
    // 姓名用字
    private static final String[] SURNAME = {
            "赵", "钱", "孙", "李", "周", "吴", "郑", "王", "冯", "陈",
            "褚", "卫", "蒋", "沈", "韩", "杨", "朱", "秦", "尤", "许"
    };

    private static final String[] GIVEN_NAME = {
            "伟", "芳", "娜", "敏", "静", "丽", "强", "磊", "军", "洋",
            "勇", "艳", "杰", "娟", "涛", "明", "超", "秀英", "霞", "平",
            "刚", "桂英", "辉", "丽华", "丹", "倩", "雪", "倩倩", "慧", "旭"
    };

    // 手机号前缀
    private static final String[] PHONE_PREFIX = {
            "130", "131", "132", "133", "134", "135", "136", "137", "138", "139",
            "150", "151", "152", "153", "154", "155", "156", "157", "158", "159",
            "180", "181", "182", "183", "184", "185", "186", "187", "188", "189"
    };

    // 地址信息
    private static final String[] PROVINCES = {
            "北京市", "上海市", "天津市", "重庆市", "河北省", "山西省", "辽宁省", "吉林省",
            "黑龙江省", "江苏省", "浙江省", "安徽省", "福建省", "江西省", "山东省"
    };

    private static final String[] CITIES = {
            "北京市", "上海市", "天津市", "广州市", "深圳市", "杭州市", "南京市", "成都市",
            "武汉市", "西安市", "青岛市", "大连市", "厦门市", "苏州市", "长沙市"
    };

    private static final String[] DISTRICTS = {
            "朝阳区", "海淀区", "浦东新区", "天河区", "福田区", "西湖区", "鼓楼区", "锦江区",
            "江汉区", "雁塔区", "市南区", "中山区", "思明区", "姑苏区", "岳麓区"
    };

    private static final String[] STREET_SUFFIX = {
            "街道", "路", "街", "巷", "胡同"
    };

    private static final String[] COMMUNITIES = {
            "阳光小区", "绿城花园", "万科城市花园", "金地自在城", "保利社区",
            "中海国际社区", "碧桂园凤凰城", "华润幸福里", "龙湖滟澜山", "融创文旅城"
    };


    public static void main(String[] args) {
        Map<String, User> userMap = generateRandomUsers(10);


        // 打印生成的数据
        for (Map.Entry<String, User> entry : userMap.entrySet()) {
            System.out.println("PIN: " + entry.getKey() + " -> " + entry.getValue());
        }
        String jsonString = JSON.toJSONString(userMap);
        System.out.println(jsonString);
        // 使用 Fastjson 反序列化
        Map<String, User> deserializedMap = JSON.parseObject(jsonString, new TypeReference<Map<String, User>>() {});

        for (Map.Entry<String, User> entry : deserializedMap.entrySet()) {
            System.out.println("PIN: " + entry.getKey() + " -> " + entry.getValue());
        }
    }


    /**
     * 生成指定数量的随机用户数据
     * @param count 要生成的用户数量
     * @return 包含用户数据的Map
     */
    public static Map<String, User> generateRandomUsers(int count) {
        Map<String, User> userMap = new HashMap<>();
        Random random = new Random();

        for (int i = 0; i < count; i++) {
            // 生成唯一标识PIN
            String pin = generateRandomPin(random);

            // 生成用户信息
            String name = generateRandomName(random);
            int age = generateRandomAge(random);
            String phone = generateRandomPhone(random);
            String idCard = generateRandomIdCard(random);
            String address = generateRandomAddress(random);

            // 创建用户对象
            User user = new User(name, age, phone, idCard, address);

            // 添加到Map中
            userMap.put(pin, user);
        }

        return userMap;
    }

    /**
     * 生成随机PIN码
     */
    private static String generateRandomPin(Random random) {
        StringBuilder pin = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            pin.append(random.nextInt(10));
        }
        return pin.toString();
    }

    /**
     * 生成随机姓名
     */
    private static String generateRandomName(Random random) {
        String surname = SURNAME[random.nextInt(SURNAME.length)];
        int nameLength = random.nextInt(2) + 1; // 1或2个字的名字

        if (nameLength == 1) {
            return surname + GIVEN_NAME[random.nextInt(GIVEN_NAME.length)];
        } else {
            return surname + GIVEN_NAME[random.nextInt(GIVEN_NAME.length)] +
                    GIVEN_NAME[random.nextInt(GIVEN_NAME.length)];
        }
    }

    /**
     * 生成随机年龄
     */
    private static int generateRandomAge(Random random) {
        return random.nextInt(50) + 18; // 18-67岁之间
    }

    /**
     * 生成随机手机号
     */
    private static String generateRandomPhone(Random random) {
        StringBuilder phone = new StringBuilder();
        phone.append(PHONE_PREFIX[random.nextInt(PHONE_PREFIX.length)]);

        for (int i = 0; i < 8; i++) {
            phone.append(random.nextInt(10));
        }

        return phone.toString();
    }

    /**
     * 生成随机身份证号（简化版，仅作示例）
     */
    private static String generateRandomIdCard(Random random) {
        StringBuilder idCard = new StringBuilder();

        // 地区码（前6位）
        for (int i = 0; i < 6; i++) {
            idCard.append(random.nextInt(10));
        }

        // 出生日期（8位）
        idCard.append("19"); // 年份以19开头
        idCard.append(random.nextInt(90) + 10); // 年份后两位 10-99
        idCard.append(String.format("%02d", random.nextInt(12) + 1)); // 月份 01-12
        idCard.append(String.format("%02d", random.nextInt(28) + 1)); // 日期 01-28

        // 顺序码（3位）
        for (int i = 0; i < 3; i++) {
            idCard.append(random.nextInt(10));
        }

        // 校验码（1位）
        idCard.append(random.nextInt(10));

        return idCard.toString();
    }

    /**
     * 生成随机地址
     */
    private static String generateRandomAddress(Random random) {
        String province = PROVINCES[random.nextInt(PROVINCES.length)];
        String city = CITIES[random.nextInt(CITIES.length)];
        String district = DISTRICTS[random.nextInt(DISTRICTS.length)];
        String community = COMMUNITIES[random.nextInt(COMMUNITIES.length)];

        int streetNumber = random.nextInt(100) + 1;
        String streetSuffix = STREET_SUFFIX[random.nextInt(STREET_SUFFIX.length)];

        int buildingNumber = random.nextInt(20) + 1;
        int roomNumber = random.nextInt(2000) + 1000;

        return String.format("%s%s%s%s%d%s%d号楼%d室",
                province, city, district, community,
                streetNumber, streetSuffix, buildingNumber, roomNumber);
    }
}
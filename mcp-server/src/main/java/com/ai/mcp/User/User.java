package com.ai.mcp.User;

/**
 * ClassName: User
 * Package: com.ai.mcp.User
 */
public class User {
    private String name;
    private int age;
    private String phone;
    private String idCard;
    private String address;

    public User(String name, int age, String phone, String idCard, String address) {
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.idCard = idCard;
        this.address = address;
    }

    // Getter方法
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getPhone() { return phone; }
    public String getIdCard() { return idCard; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return String.format("User{name='%s', age=%d, phone='%s', idCard='%s', address='%s'}",
                name, age, phone, idCard, address);
    }
}

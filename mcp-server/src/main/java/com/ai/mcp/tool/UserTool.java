package com.ai.mcp.tool;

import com.ai.mcp.User.User;

import com.alibaba.fastjson2.TypeReference;
import com.alibaba.fastjson2.JSON;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import javax.print.attribute.standard.PrinterURI;
import java.util.Map;

import static com.ai.mcp.User.UserDataGenerator.generateRandomUsers;

/**
 * ClassName: UserTool
 * Package: com.ai.mcp.tool
 */
@Service
public class UserTool {
    Map<String, User> userMap;
    {
        String users = "{\"55418629\":{\"address\":\"北京市深圳市天河区保利社区5街道19号楼2695室\",\"age\":57,\"idCard\":\"069667194308098150\",\"name\":\"李旭\",\"phone\":\"13557484987\"},\"54673665\":{\"address\":\"山西省杭州市思明区龙湖滟澜山15街道8号楼2075室\",\"age\":67,\"idCard\":\"486817196005216732\",\"name\":\"陈杰\",\"phone\":\"18304605399\"},\"33656244\":{\"address\":\"福建省深圳市岳麓区碧桂园凤凰城13胡同15号楼2406室\",\"age\":23,\"idCard\":\"274637194912160802\",\"name\":\"沈杰霞\",\"phone\":\"18747553348\"},\"32848033\":{\"address\":\"江西省长沙市天河区中海国际社区62胡同12号楼1468室\",\"age\":18,\"idCard\":\"989727194601143286\",\"name\":\"秦强静\",\"phone\":\"13143457010\"},\"48573827\":{\"address\":\"吉林省大连市姑苏区保利社区95胡同13号楼1543室\",\"age\":28,\"idCard\":\"190172193806173606\",\"name\":\"蒋桂英\",\"phone\":\"13501371677\"},\"74624014\":{\"address\":\"山西省苏州市西湖区龙湖滟澜山40路9号楼2743室\",\"age\":51,\"idCard\":\"992537198607013290\",\"name\":\"孙芳\",\"phone\":\"15873752615\"},\"61260406\":{\"address\":\"江西省北京市中山区保利社区47巷14号楼2594室\",\"age\":45,\"idCard\":\"054569192207067926\",\"name\":\"周伟桂英\",\"phone\":\"15604134366\"},\"30362950\":{\"address\":\"江苏省北京市海淀区华润幸福里84街11号楼1673室\",\"age\":22,\"idCard\":\"608290194605075338\",\"name\":\"李娟娟\",\"phone\":\"15002477917\"},\"75102076\":{\"address\":\"江西省深圳市岳麓区华润幸福里56胡同7号楼2887室\",\"age\":18,\"idCard\":\"225115193806011665\",\"name\":\"许勇芳\",\"phone\":\"15253542693\"},\"01727050\":{\"address\":\"河北省杭州市锦江区绿城花园63胡同6号楼1592室\",\"age\":28,\"idCard\":\"916620194005051360\",\"name\":\"尤雪\",\"phone\":\"13690348266\"}}";
        this.userMap = JSON.parseObject(users, new TypeReference<Map<String, User>>(){});
    }

    @Tool(description = "根据用户提供的pin获取用户信息")
    public String getScore(String pin) {
        if(userMap.containsKey(pin)){
            return JSON.toJSONString(userMap.get(pin));
        }
        return "未检索到当前用户"+pin;
    }
}

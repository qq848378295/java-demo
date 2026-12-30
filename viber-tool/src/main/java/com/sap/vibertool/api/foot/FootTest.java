package com.sap.vibertool.api.foot;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;

public class FootTest {
    public static void main(String[] args) {
        List<String> lines = FileUtil.readLines(
                "C:\\Users\\84837\\antigravity-code\\java-demo\\viber-tool\\src\\main\\java\\com\\sap\\vibertool\\api\\foot\\data.txt",
                Charset.defaultCharset());

        Map<String, List<Integer>> map = new HashMap<>();
        for (var item : lines) {
            String[] arr = item.split("\t");
            String name = arr[0];
            Integer v = Integer.parseInt(arr[1]);
            if (!map.containsKey(name)) {
                map.put(name, new ArrayList<>());
            }
            map.get(name).add(v);
            // System.out.println(JSONUtil.toJsonStr(arr));
        }
        System.out.println(lines.size());

    }
}

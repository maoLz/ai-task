package com.alc.code;


import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
@Data
public class ImportIndex {

    private final Map<String, List<String>> simpleNameIndex = new HashMap<>();


    public void put(String simple, String fqcn) {
        List<String> arr = simpleNameIndex.get(simple);
        if(arr == null){
            arr = new ArrayList<>();
            arr.add(fqcn);
            simpleNameIndex.put(simple,arr);
            return;
        }
        if(!arr.contains(fqcn)){
            arr.add(fqcn);
        }
    }


}

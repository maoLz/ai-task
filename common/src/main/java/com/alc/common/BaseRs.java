package com.alc.common;


import lombok.Data;

import java.util.Date;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/26
 */
@Data
public class BaseRs {

    private String uuid;

    private Date createDate;

    private Date updateDate;

}

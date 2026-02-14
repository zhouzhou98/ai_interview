package com.zhou.interview.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import com.zhou.interview.utils.IdGenerateUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author :suyuzhou
 * @date :20240111
 * @description 通用data
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseDataModel extends BaseEntityDataModel {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    protected Long id;

    public Long getId() {
        if (id == null) {

            id = IdGenerateUtils.getSnowflakeUtils().nextId();
        }
        return id;
    }
}

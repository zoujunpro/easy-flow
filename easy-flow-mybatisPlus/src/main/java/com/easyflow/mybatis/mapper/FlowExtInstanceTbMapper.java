package com.easyflow.mybatis.mapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.easyflow.engine.entity.FlowExtInstanceTb;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author zou'jun
* @description 针对表【flow_ext_instance_tb】的数据库操作Mapper
* @createDate 2024-01-29 13:08:19
* @Entity com.easyflow.bmp.mybatis.domain.FlowExtInstanceTb
*/
public interface FlowExtInstanceTbMapper extends BaseMapper<FlowExtInstanceTb> {

    FlowExtInstanceTb selectOneByInstanceId(@Param("instanceId") Long instanceId);


}





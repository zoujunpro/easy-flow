package com.easyflow.bmp.mybatis.mapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.easyflow.engine.entity.FlowProcessTb;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author zou'jun
* @description 针对表【flow_process_tb(流程定义表)】的数据库操作Mapper
* @createDate 2024-01-27 12:02:51
* @Entity com.easyflow.bmp.mybatis.domain.FlowProcessTb
*/
public interface FlowProcessTbMapper extends BaseMapper<FlowProcessTb> {
    List<FlowProcessTb> selectAllByProcessKeyAndProcessVersionAndTenantIdOrderByProcessVersionDesc(@Param("processKey") String processKey, @Param("processVersion") Integer processVersion, @Param("tenantId") String tenantId);

}





package cn.ijiami.pay.service;

import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.FapiaoAddDetailsVo;
import cn.ijiami.common.vo.FapiaoDetailsVo;
import cn.ijiami.common.vo.FapiaoListVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.pay.entity.PayFapiaoDetails;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author cyl
 * @since 2023-03-27
 */
public interface IPayFapiaoDetailsService extends IService<PayFapiaoDetails> {


    /**
     * 发票批量申请
     * @param batchDTO
     * @return
     */
    BaseResponse<FapiaoAddDetailsVo> batchFapiaoDetails(BatchDTO batchDTO);


    /**
     * 添加发票
     * @param fapiaoAddDTO
     * @return
     */
    BaseResponse<Boolean> addFapiao(FapiaoAddDTO fapiaoAddDTO);



    /**
     * 发票分页列表
     * @param fapiaoListDTO
     * @return
     */
    BaseResponse<CommonPageInfo<FapiaoListVo>> fapiaoPageList(FapiaoListDTO fapiaoListDTO, Long userId, Integer isShow);

    /**
     * 发票分页列表
     * @param fapiaoListDTO
     * @return
     */
    BaseResponse<List<FapiaoListVo>> exportFapiaoList(FapiaoListDTO fapiaoListDTO, Long userId, Integer isShow);

    /**
     * 发票批量隐藏
     * @param batchDTO
     * @return
     */
    BaseResponse<Boolean> hiddenFapiao(BatchDTO batchDTO);

    /**
     * 获取发票详情
     * @param fapiaoDetailDTO
     * @param
     * @return
     */
    BaseResponse<FapiaoDetailsVo> getFapiaoResult(FapiaoDetailDTO fapiaoDetailDTO);

    /**
     * 操作开票
     * @param fapiaoOperateDTO
     * @return
     */
    BaseResponse<Boolean> operateFapiao(FapiaoOperateDTO fapiaoOperateDTO);

}

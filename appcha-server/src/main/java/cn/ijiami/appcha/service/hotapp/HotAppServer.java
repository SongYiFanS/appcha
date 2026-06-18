package cn.ijiami.appcha.service.hotapp;

import cn.ijiami.common.dto.hotapp.HotAppDetailDto;
import cn.ijiami.common.dto.hotapp.HotAppDto;
import cn.ijiami.common.vo.CategoryTypeVo;
import cn.ijiami.common.vo.hotapp.HotAppVo;

import java.util.List;
import java.util.Map;

/**
 * @author syf
 * @date 2026-2-25 11:56
 */

public interface HotAppServer {


    /**
     * 热门新应用列表
     * @param hotAppDto
     * @return
     */
    Map<Integer,List<HotAppVo>> list(HotAppDto hotAppDto);


    List<HotAppVo> detailList(HotAppDetailDto hotAppDetailDto);

    List<CategoryTypeVo> categoryList(Integer yearMonth);
}

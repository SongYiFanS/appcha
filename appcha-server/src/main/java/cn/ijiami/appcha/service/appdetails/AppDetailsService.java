package cn.ijiami.appcha.service.appdetails;

import cn.ijiami.common.dto.appdetails.AppChannelDetailDto;
import cn.ijiami.common.dto.appdetails.AppChannelDto;
import cn.ijiami.common.dto.appdetails.EqualCompanyAppDto;
import cn.ijiami.common.vo.appdetails.AppChannelVo;
import cn.ijiami.common.vo.appdetails.EqualCompanyAppVo;
import cn.zyn.framework.web.page.PageList;

import java.io.IOException;
import java.util.Map;

/**
 * @author syf
 * @date 2026-3-2 11:57
 */

public interface AppDetailsService {

    /**
     * 应用商店信息
     *
     * @param appChannelDto
     * @return
     */
    Map<String, Object> channelInfo(AppChannelDto appChannelDto) throws Exception;

    Map<String, Object> channelInfoHomePage(AppChannelDto appChannelDto) throws Exception;

    AppChannelVo channelInfoDetail(AppChannelDetailDto appChannelDetailDto) throws Exception;

    /**
     * 同开发者/运营者应用
     *
     * @param equalCompanyAppDto
     * @return
     */
    PageList<EqualCompanyAppVo> equalCompanyApp(EqualCompanyAppDto equalCompanyAppDto) throws IOException;

    /**
     * 已上架应用商店列表
     *
     * @param appChannelDto
     * @return
     */
    PageList<AppChannelVo> channelList(AppChannelDto appChannelDto) throws IOException;

}


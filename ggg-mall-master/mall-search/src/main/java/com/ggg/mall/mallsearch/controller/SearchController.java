package com.ggg.mall.mallsearch.controller;

import com.ggg.mall.mallsearch.service.MallSearchService;
import com.ggg.mall.mallsearch.vo.SearchParam;
import com.ggg.mall.mallsearch.vo.SearchResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class SearchController {

    @Autowired
    private MallSearchService mallSearchService;

    /**
     * 检索处理
     * @param param
     * @return
     */
    @GetMapping(value = {"/list.html","/","/index.html"})
    public String listPage(SearchParam param, Model model){

        // 通过对应的Service根据传递过来的相关的信息去ES中检索对应的数据
        SearchResult search = mallSearchService.search(param);
        model.addAttribute("result",search);
        return "index";
    }

}

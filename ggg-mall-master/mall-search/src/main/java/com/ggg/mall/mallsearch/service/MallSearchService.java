package com.ggg.mall.mallsearch.service;

import com.ggg.mall.mallsearch.vo.SearchParam;
import com.ggg.mall.mallsearch.vo.SearchResult;

public interface MallSearchService {

    SearchResult search(SearchParam param);
}

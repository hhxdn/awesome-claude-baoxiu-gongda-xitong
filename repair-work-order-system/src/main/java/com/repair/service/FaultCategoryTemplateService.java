package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.FaultCategoryDTO;
import com.repair.entity.FaultCategory;
import com.repair.mapper.FaultCategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class FaultCategoryTemplateService {

    @Autowired
    private FaultCategoryMapper faultCategoryMapper;

    public void applyOfficeTemplate() {
        String[] categories = {"水电", "门窗", "空调", "网络", "办公设备", "消防设施", "其他"};
        for (String category : categories) {
            FaultCategory fc = FaultCategory.builder()
                  .name(category)
                    .status(1)
                  .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
             .deleted(0)
                    .build();
            faultCategoryMapper.insert(fc);
        }
    }

    public void applySchoolTemplate() {
     String[] categories = {"教室设施", "宿舍设施", "食堂设施", "运动场地", "网络", "电气", "其他"};
        for (String category : categories) {
            FaultCategory fc = FaultCategory.builder()
                    .name(category)
                    .status(1)
                  .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .deleted(0)
             .build();
            faultCategoryMapper.insert(fc);
        }
    }

    public void applyHospitalTemplate() {
        String[] categories = {"医疗设备", "建筑设施", "水电", "网络", "消防", "其他"};
        for (String category : categories) {
       FaultCategory fc = FaultCategory.builder()
                    .name(category)
            .status(1)
                .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
               .deleted(0)
                    .build();
            faultCategoryMapper.insert(fc);
        }
    }

    public void reorderCategories(List<Long> categoryIds) {
        for (int i = 0; i < categoryIds.size(); i++) {
            FaultCategory category = faultCategoryMapper.selectById(categoryIds.get(i));
     if (category != null) {
              category.setSortOrder(i);
                faultCategoryMapper.updateById(category);
            }
     }
    }
}

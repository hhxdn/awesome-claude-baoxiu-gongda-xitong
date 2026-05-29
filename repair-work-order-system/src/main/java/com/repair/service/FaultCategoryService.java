package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.entity.FaultCategory;
import com.repair.entity.WorkOrder;
import com.repair.exception.BusinessException;
import com.repair.mapper.FaultCategoryMapper;
import com.repair.mapper.WorkOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FaultCategoryService {

    @Autowired
    private FaultCategoryMapper faultCategoryMapper;
    @Autowired
    private WorkOrderMapper workOrderMapper;

    public FaultCategory createCategory(FaultCategory category) {
        category.setSortOrder(category.getSortOrder() != null ? category.getSortOrder() : 0);
        category.setStatus(1);
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        category.setDeleted(0);
        faultCategoryMapper.insert(category);
        return category;
    }

    public FaultCategory updateCategory(FaultCategory category) {
        FaultCategory existing = faultCategoryMapper.selectById(category.getId());
        if (existing == null) throw new BusinessException("Category not found");

        existing.setName(category.getName());
        if (category.getParentId() != null) existing.setParentId(category.getParentId());
        if (category.getDescription() != null) existing.setDescription(category.getDescription());
        if (category.getSortOrder() != null) existing.setSortOrder(category.getSortOrder());
        existing.setUpdatedAt(LocalDateTime.now());
        faultCategoryMapper.updateById(existing);
        return existing;
    }

    public void deleteCategory(Long id) {
        FaultCategory category = faultCategoryMapper.selectById(id);
        if (category == null) throw new BusinessException("Category not found");

        List<FaultCategory> subCategories = faultCategoryMapper.selectList(
                new QueryWrapper<FaultCategory>().eq("parent_id", id).eq("deleted", 0));
        if (!subCategories.isEmpty()) throw new BusinessException("Cannot delete category with subcategories");

        long count = workOrderMapper.selectCount(new QueryWrapper<WorkOrder>()
                .eq("fault_category_id", id).eq("deleted", 0));
        if (count > 0) throw new BusinessException("Cannot delete category with associated work orders");

        category.setDeleted(1);
        faultCategoryMapper.updateById(category);
    }

    public void toggleCategory(Long id) {
        FaultCategory category = faultCategoryMapper.selectById(id);
        if (category == null) throw new BusinessException("Category not found");
        category.setStatus(category.getStatus() == 1 ? 0 : 1);
        faultCategoryMapper.updateById(category);
    }

    public List<FaultCategory> getCategoryTree() {
        List<FaultCategory> all = faultCategoryMapper.selectList(
                new QueryWrapper<FaultCategory>().eq("deleted", 0).orderByAsc("sort_order"));
        return buildTree(all, 0L);
    }

    private List<FaultCategory> buildTree(List<FaultCategory> all, Long parentId) {
        return all.stream()
                .filter(c -> Objects.equals(c.getParentId(), parentId))
                .peek(c -> c.setChildren(buildTree(all, c.getId())))
                .collect(Collectors.toList());
    }

    public void updateSortOrder(List<Map<String, Object>> sortList) {
        for (Map<String, Object> item : sortList) {
            Long id = Long.valueOf(item.get("id").toString());
            Integer sortOrder = Integer.valueOf(item.get("sortOrder").toString());
            FaultCategory category = faultCategoryMapper.selectById(id);
            if (category != null) {
                category.setSortOrder(sortOrder);
                faultCategoryMapper.updateById(category);
            }
        }
    }

    public List<Map<String, Object>> getTemplates() {
        List<Map<String, Object>> templates = new ArrayList<>();

        Map<String, Object> office = new LinkedHashMap<>();
        office.put("id", "office");
        office.put("name", "办公楼模板");
        office.put("description", "适用于企业办公楼的故障分类");
        office.put("categories", Arrays.asList(
                mapOf("name", "电力故障", "children", Arrays.asList(
                        mapOf("name", "照明故障"), mapOf("name", "插座故障"), mapOf("name", "配电箱故障"))),
                mapOf("name", "空调故障", "children", Arrays.asList(
                        mapOf("name", "不制冷"), mapOf("name", "漏水"), mapOf("name", "噪音大"))),
                mapOf("name", "水暖故障", "children", Arrays.asList(
                        mapOf("name", "水管漏水"), mapOf("name", "下水道堵塞"), mapOf("name", "暖气不热"))),
                mapOf("name", "门窗家具", "children", Arrays.asList(
                        mapOf("name", "门锁损坏"), mapOf("name", "窗户破损"), mapOf("name", "办公桌椅"))),
                mapOf("name", "网络通讯", "children", Arrays.asList(
                        mapOf("name", "网络中断"), mapOf("name", "电话故障"), mapOf("name", "会议室设备")))
        ));
        templates.add(office);

        Map<String, Object> school = new LinkedHashMap<>();
        school.put("id", "school");
        school.put("name", "学校模板");
        school.put("description", "适用于学校的故障分类");
        school.put("categories", Arrays.asList(
                mapOf("name", "教学设备", "children", Arrays.asList(
                        mapOf("name", "投影仪故障"), mapOf("name", "黑板损坏"), mapOf("name", "电脑故障"))),
                mapOf("name", "水电设施", "children", Arrays.asList(
                        mapOf("name", "照明故障"), mapOf("name", "水管漏水"), mapOf("name", "饮水机故障"))),
                mapOf("name", "校园设施", "children", Arrays.asList(
                        mapOf("name", "体育器材"), mapOf("name", "桌椅损坏"), mapOf("name", "门窗玻璃")))
        ));
        templates.add(school);

        Map<String, Object> hospital = new LinkedHashMap<>();
        hospital.put("id", "hospital");
        hospital.put("name", "医院模板");
        hospital.put("description", "适用于医院的故障分类");
        hospital.put("categories", Arrays.asList(
                mapOf("name", "医疗设备", "children", Arrays.asList(
                        mapOf("name", "检查设备"), mapOf("name", "监护设备"), mapOf("name", "手术设备"))),
                mapOf("name", "基础设施", "children", Arrays.asList(
                        mapOf("name", "供电系统"), mapOf("name", "供水系统"), mapOf("name", "空调系统"))),
                mapOf("name", "通用设施", "children", Arrays.asList(
                        mapOf("name", "电梯故障"), mapOf("name", "门窗损坏"), mapOf("name", "卫生间故障")))
        ));
        templates.add(hospital);

        return templates;
    }

    @SuppressWarnings("unchecked")
    public void applyTemplate(String templateId) {
        List<Map<String, Object>> templates = getTemplates();
        for (Map<String, Object> t : templates) {
            if (t.get("id").equals(templateId)) {
                List<Map<String, Object>> categories = (List<Map<String, Object>>) t.get("categories");
                if (categories != null) {
                    for (Map<String, Object> cat : categories) {
                        FaultCategory parent = FaultCategory.builder()
                                .name((String) cat.get("name")).parentId(0L)
                                .sortOrder(0).status(1).createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now()).deleted(0).build();
                        faultCategoryMapper.insert(parent);

                        List<Map<String, String>> children = (List<Map<String, String>>) cat.get("children");
                        if (children != null) {
                            for (Map<String, String> child : children) {
                                FaultCategory sub = FaultCategory.builder()
                                        .name(child.get("name")).parentId(parent.getId())
                                        .sortOrder(0).status(1).createdAt(LocalDateTime.now())
                                        .updatedAt(LocalDateTime.now()).deleted(0).build();
                                faultCategoryMapper.insert(sub);
                            }
                        }
                    }
                }
                break;
            }
        }
    }

    private Map<String, String> mapOf(String key, String value) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(key, value);
        return m;
    }
}

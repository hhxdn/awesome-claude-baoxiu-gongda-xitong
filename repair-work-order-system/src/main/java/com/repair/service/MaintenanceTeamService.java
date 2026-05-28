package com.repair.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.repair.dto.MaintenanceTeamDTO;
import com.repair.entity.MaintenanceTeam;
import com.repair.entity.TeamMember;
import com.repair.exception.BusinessException;
import com.repair.mapper.MaintenanceTeamMapper;
import com.repair.mapper.TeamMemberMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MaintenanceTeamService {

    @Autowired
    private MaintenanceTeamMapper maintenanceTeamMapper;

    @Autowired
    private TeamMemberMapper teamMemberMapper;

    public MaintenanceTeamDTO createTeam(MaintenanceTeamDTO dto) {
        MaintenanceTeam team = MaintenanceTeam.builder()
                .name(dto.getName())
                .leaderId(dto.getLeaderId())
              .description(dto.getDescription())
                .status(1)
                .createdAt(LocalDateTime.now())
           .updatedAt(LocalDateTime.now())
                .deleted(0)
             .build();

        maintenanceTeamMapper.insert(team);

        if (dto.getMemberIds() != null && !dto.getMemberIds().isEmpty()) {
            for (Long memberId : dto.getMemberIds()) {
            TeamMember member = TeamMember.builder()
                  .teamId(team.getId())
                   .userId(memberId)
                     .createdAt(LocalDateTime.now())
                        .build();
             teamMemberMapper.insert(member);
    }
        }

        dto.setId(team.getId());
        return dto;
    }

    public MaintenanceTeamDTO updateTeam(MaintenanceTeamDTO dto) {
        MaintenanceTeam team = maintenanceTeamMapper.selectById(dto.getId());
        if (team == null) {
            throw new BusinessException("Team not found");
        }

        team.setName(dto.getName());
        team.setLeaderId(dto.getLeaderId());
        team.setDescription(dto.getDescription());
        team.setUpdatedAt(LocalDateTime.now());
        maintenanceTeamMapper.updateById(team);

        return dto;
    }

    public void deleteTeam(Long id) {
        MaintenanceTeam team = maintenanceTeamMapper.selectById(id);
        if (team == null) {
            throw new BusinessException("Team not found");
        }

        team.setDeleted(1);
        maintenanceTeamMapper.updateById(team);

        teamMemberMapper.delete(new QueryWrapper<TeamMember>()
                .eq("team_id", id));
    }

    public MaintenanceTeamDTO getTeam(Long id) {
        MaintenanceTeam team = maintenanceTeamMapper.selectById(id);
        if (team == null) {
            throw new BusinessException("Team not found");
        }
        List<TeamMember> members = teamMemberMapper.selectList(new QueryWrapper<TeamMember>()
            .eq("team_id", id));

        return MaintenanceTeamDTO.builder()
            .id(team.getId())
              .name(team.getName())
              .leaderId(team.getLeaderId())
                .description(team.getDescription())
              .status(team.getStatus())
       .memberIds(members.stream().map(TeamMember::getUserId).collect(Collectors.toList()))
                .build();
    }

    public List<MaintenanceTeam> listTeams() {
        return maintenanceTeamMapper.selectList(new QueryWrapper<MaintenanceTeam>()
         .eq("deleted", 0));
    }

    public void addTeamMember(Long teamId, Long userId) {
        MaintenanceTeam team = maintenanceTeamMapper.selectById(teamId);
        if (team == null) {
            throw new BusinessException("Team not found");
        }

        TeamMember existing = teamMemberMapper.selectOne(new QueryWrapper<TeamMember>()
          .eq("team_id", teamId)
             .eq("user_id", userId));

        if (existing != null) {
          throw new BusinessException("User already in team");
        }

      TeamMember member = TeamMember.builder()
              .teamId(teamId)
                .userId(userId)
                .createdAt(LocalDateTime.now())
              .build();
        teamMemberMapper.insert(member);
    }

    public void removeTeamMember(Long teamId, Long userId) {
        teamMemberMapper.delete(new QueryWrapper<TeamMember>()
           .eq("team_id", teamId)
             .eq("user_id", userId));
    }
}

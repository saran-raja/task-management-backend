package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.Project;
import com.example.taskmanagement.entity.Team;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDetailsResponse {
    private Project project;
    private List<Team> teams;
}

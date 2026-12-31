package com.infy.infyinterns;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.infy.infyinterns.api.ProjectAllocationAPI;
import com.infy.infyinterns.dto.MentorDTO;
import com.infy.infyinterns.dto.ProjectDTO;
import com.infy.infyinterns.exception.InfyInternException;
import com.infy.infyinterns.service.ProjectAllocationService;

@WebMvcTest
public class InfyInternUrlTest {

    @Autowired
    private ProjectAllocationAPI projectAllocationAPI;

    @MockBean
    private ProjectAllocationService projectService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    public void ProjectAllocationValidTest() throws JsonProcessingException, Exception {

        ProjectDTO project = new ProjectDTO();
        project.setProjectId(101);
        project.setIdeaOwner(1001);
        project.setReleaseDate(LocalDate.of(2026, 12, 31));
        project.setProjectName("Task Management");

        MentorDTO mentorDTO = new MentorDTO();
        mentorDTO.setMentorId(1004);
        project.setMentorDTO(mentorDTO);

        when(projectService.allocateProject(any(ProjectDTO.class)))
                .thenReturn(101);

        mockMvc.perform(MockMvcRequestBuilders
                .post("/infyinterns/project")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(project)))
                .andExpect(MockMvcResultMatchers.status().is(201))
                .andExpect(MockMvcResultMatchers.content()
                        .string("New project allocated to the mentor with project Id : 101"));

    }

    @Test
    public void projectAllocateInvlaidTest1() throws JsonProcessingException, Exception {

        ProjectDTO project = new ProjectDTO();
        project.setProjectId(101);
        project.setIdeaOwner(1001);
        project.setReleaseDate(LocalDate.of(2026, 12, 31));
        project.setProjectName(null);

        MentorDTO mentorDTO = new MentorDTO();
        mentorDTO.setMentorId(1004);
        project.setMentorDTO(mentorDTO);

        // No need to do this , coz @Valid will never call the service method
        // when(projectService.allocateProject(any(ProjectDTO.class)))
        // .thenThrow(new InfyInternException("Please provide project name"));

        mockMvc.perform(MockMvcRequestBuilders
                .post("/infyinterns/project")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(project)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(400))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorMessage").value("Please provide project name"));

    }

    @Test
    @DisplayName("Mentor Detail not found")
    public void projectAllocateInvlaidTest2() throws Exception{


        ProjectDTO project = new ProjectDTO();
        project.setProjectId(101);
        project.setIdeaOwner(1001);
        project.setReleaseDate(LocalDate.of(2026, 12, 31));
        project.setProjectName("Task Manager");

        MentorDTO mentorDTO = new MentorDTO();
        mentorDTO.setMentorId(1004);
        project.setMentorDTO(mentorDTO);


        when(projectService.allocateProject(any(ProjectDTO.class)))
            .thenThrow(new InfyInternException("Service.MENTOR_NOT_FOUND"));

        
        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/infyinterns/project")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(project)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(400))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorMessage").value("Mentor details not found"));

    }

    @Test
    @DisplayName("Successfully fetch Mentors")
    public void Test4() throws Exception{

        List<MentorDTO> mentorDTOs = List.of(
            new MentorDTO(1002, "Warner", 2)
        );

        when(projectService.getMentors(2))
                .thenReturn(mentorDTOs);

        
        mockMvc.perform(
            MockMvcRequestBuilders.get("/infyinterns/mentor/{numberOfProject}",2)
        )   
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1))
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].mentorId").value(1002))
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].mentorName").value("Warner"))
            .andExpect(MockMvcResultMatchers.jsonPath("$[0].numberOfProjectsMentored").value(2));
        
    }


    @Test
    public void Test5() throws Exception{

        when(projectService.getMentors(4))
                .thenThrow(new InfyInternException("Service.MENTOR_NOT_FOUND"));

        mockMvc.perform(MockMvcRequestBuilders
                            .get("/infyinterns/mentor/4")
        )
                    .andExpect(MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(400))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorMessage").value("Mentor details not found"));

    }


    @Test
    public void Test6() throws Exception{


        // When method is void we do somethign like this
        doNothing().when(projectService).updateProjectMentor(12, 1004);

        mockMvc.perform(MockMvcRequestBuilders.put("/infyinterns/project/12/1004")             
    )   

                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.content().string("Project mentor successfully updated."));

    }


    @Test
    public void Test7() throws Exception{


        // When method is void we do somethign like this

        doThrow(new InfyInternException("Mentor id should be of 4 digits")).when(projectService).updateProjectMentor(12, 999);

        mockMvc.perform(MockMvcRequestBuilders.put("/infyinterns/project/12/999")             
    )   

                    .andExpect(MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.errorMessage").value("Mentor id should be of 4 digits"))
                    .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(400));

    }

    @Test
    public void Test8() throws Exception{


        // When method is void we do somethign like this

        doThrow(new InfyInternException("Service.PROJECT_NOT_FOUND")).when(projectService).updateProjectMentor(12, 1004);

        mockMvc.perform(MockMvcRequestBuilders.put("/infyinterns/project/12/1004")             
    )   

                    .andExpect(MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.errorMessage").value("Project details not found"))
                    .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(400));
    }


     @Test
    public void Test9() throws Exception{


        // When method is void we do somethign like this

        doNothing().when(projectService).deleteProject(5);

        mockMvc.perform(MockMvcRequestBuilders.delete("/infyinterns/project/5")             
    )   

                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.content().string("Project successfully deleted."));
    }


    @Test
    public void Test10() throws Exception{

        doThrow(new InfyInternException("Service.PROJECT_NOT_FOUND"))
                    .when(projectService).deleteProject(5);

        
        mockMvc.perform(MockMvcRequestBuilders.delete("/infyinterns/project/5"))
                    .andExpect(MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(400))
                    .andExpect(MockMvcResultMatchers.jsonPath("$.errorMessage").value("Project details not found"));
    }

}

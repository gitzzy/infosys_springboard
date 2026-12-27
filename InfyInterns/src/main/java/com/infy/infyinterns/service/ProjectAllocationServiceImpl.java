package com.infy.infyinterns.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.infy.infyinterns.dto.MentorDTO;
import com.infy.infyinterns.dto.ProjectDTO;
import com.infy.infyinterns.entity.Mentor;
import com.infy.infyinterns.entity.Project;
import com.infy.infyinterns.exception.InfyInternException;
import com.infy.infyinterns.repository.MentorRepository;
import com.infy.infyinterns.repository.ProjectRepository;

@Service(value = "projectService")
@Transactional
public class ProjectAllocationServiceImpl implements ProjectAllocationService {

	@Autowired
	private ProjectRepository projectRepository;
	@Autowired
	private MentorRepository mentorRepository;

	@Override
	public Integer allocateProject(ProjectDTO project) throws InfyInternException {

		Optional<Mentor> mentor = mentorRepository.findById(project.getMentorDTO().getMentorId());

		if (mentor.isEmpty()) {
			throw new InfyInternException("Service.MENTOR_NOT_FOUND");
		}
		if (mentor.get().getNumberOfProjectsMentored() >= 3) {
			throw new InfyInternException("Service.CANNOT_ALLOCATE_PROJECT");
		}

		Project newProject = new Project();
		newProject.setProjectName(project.getProjectName());
		newProject.setIdeaOwner(project.getIdeaOwner());
		newProject.setReleaseDate(project.getReleaseDate());

		Mentor existingMentor = mentor.get();
		existingMentor.setNumberOfProjectsMentored(existingMentor.getNumberOfProjectsMentored() + 1);
		newProject.setMentor(existingMentor);

		return projectRepository.save(newProject).getProjectId();
	}

	@Override
	public List<MentorDTO> getMentors(Integer numberOfProjectsMentored) throws InfyInternException {

		List<Mentor> mentorList = mentorRepository.findByNumberOfProjectsMentored(numberOfProjectsMentored);

		if (mentorList.isEmpty()) {
			throw new InfyInternException("Service.MENTOR_NOT_FOUND");
		}

		List<MentorDTO> mentorDtoList = new ArrayList<>();

		for (Mentor i : mentorList) {

			MentorDTO temp = new MentorDTO();
			temp.setMentorId(i.getMentorId());
			temp.setMentorName(i.getMentorName());
			temp.setNumberOfProjectsMentored(i.getNumberOfProjectsMentored());

			mentorDtoList.add(temp);
		}

		return mentorDtoList;
	}

	@Override
	public void updateProjectMentor(Integer projectId, Integer mentorId) throws InfyInternException {

		Optional<Mentor> mentor = mentorRepository.findById(mentorId);

		if (mentor.isEmpty()) {
			throw new InfyInternException("Service.MENTOR_NOT_FOUND");
		}

		if (mentor.get().getNumberOfProjectsMentored() >= 3) {
			throw new InfyInternException("Service.CANNOT_ALLOCATE_PROJECT");
		}

		Optional<Project> project = projectRepository.findById(projectId);

		if (project.isEmpty()) {
			throw new InfyInternException("Service.PROJECT_NOT_FOUND");
		}

		Project existingProject = project.get();
		Mentor newMentor = mentor.get();
		Mentor previousMentor = existingProject.getMentor();

		if (previousMentor != null && previousMentor.equals(newMentor)) {
			return;
		}

		if (previousMentor != null && previousMentor.getNumberOfProjectsMentored() > 0) {
			previousMentor.setNumberOfProjectsMentored(previousMentor.getNumberOfProjectsMentored() - 1);
			mentorRepository.save(previousMentor);
		}

		existingProject.setMentor(newMentor);
		newMentor.setNumberOfProjectsMentored(newMentor.getNumberOfProjectsMentored() + 1);
		mentorRepository.save(newMentor);
		projectRepository.save(existingProject);
	}

	@Override
	public void deleteProject(Integer projectId) throws InfyInternException {

		Optional<Project> project = projectRepository.findById(projectId);

		if (project.isEmpty()) {
			throw new InfyInternException("Service.PROJECT_NOT_FOUND");
		}

		Project temp = project.get();

		if (temp.getMentor() != null) {

			Mentor mentor = temp.getMentor();
			if (mentor.getNumberOfProjectsMentored() > 0) {
				mentor.setNumberOfProjectsMentored(mentor.getNumberOfProjectsMentored() - 1);
			}
			temp.setMentor(null);
			mentorRepository.save(mentor);
		}
		projectRepository.delete(temp);
	}

}

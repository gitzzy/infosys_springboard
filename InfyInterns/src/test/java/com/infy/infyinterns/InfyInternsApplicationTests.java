package com.infy.infyinterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

import com.infy.infyinterns.dto.MentorDTO;
import com.infy.infyinterns.dto.ProjectDTO;
import com.infy.infyinterns.entity.Mentor;
import com.infy.infyinterns.exception.InfyInternException;
import com.infy.infyinterns.repository.MentorRepository;
import com.infy.infyinterns.service.ProjectAllocationService;
import com.infy.infyinterns.service.ProjectAllocationServiceImpl;


@SpringBootTest
public class InfyInternsApplicationTests {

	@Mock
	private MentorRepository mentorRepository;

	@InjectMocks
	private ProjectAllocationService projectAllocationService = new ProjectAllocationServiceImpl();

	@Test
	public void allocateProjectCannotAllocateTest() throws InfyInternException {

		ProjectDTO temp = new ProjectDTO();
		MentorDTO mentorDTO = new MentorDTO();
		mentorDTO.setMentorId(1001);
		temp.setMentorDTO(mentorDTO);

		Mentor mentor = new Mentor();
		mentor.setMentorId(1001);
		mentor.setNumberOfProjectsMentored(4);

		Mockito.when(mentorRepository.findById(1001))
				.thenReturn(Optional.of(mentor));

		InfyInternException exception = assertThrows(
			InfyInternException.class,
			() -> projectAllocationService.allocateProject(temp)
		);
		assertEquals("Service.CANNOT_ALLOCATE_PROJECT", exception.getMessage());

	}

	@Test
	public void allocateProjectMentorNotFoundTest() throws InfyInternException {

		ProjectDTO temp = new ProjectDTO();

		MentorDTO obj = new MentorDTO();
		obj.setMentorId(2009);

		temp.setMentorDTO(obj);

		Mockito.when(mentorRepository.findById(2009))
				.thenReturn(Optional.empty());

		InfyInternException exception = assertThrows(
			InfyInternException.class,
			() -> projectAllocationService.allocateProject(temp)
		);
		assertEquals("Service.MENTOR_NOT_FOUND", exception.getMessage());

	}
}

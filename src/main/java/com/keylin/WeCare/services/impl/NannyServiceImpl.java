package com.keylin.WeCare.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.keylin.WeCare.dto.NannyDto;
import com.keylin.WeCare.entities.Nanny;
import com.keylin.WeCare.repositories.NannyRepository;
import com.keylin.WeCare.services.NannyService;

import jakarta.persistence.EntityNotFoundException;

@Service
public class NannyServiceImpl implements NannyService {

	// The loggers to give detailed info when running in console
	private final Logger log = LoggerFactory.getLogger(NannyServiceImpl.class);

	@Autowired
	private NannyRepository nannyRepository;

	// Constructor

	public NannyServiceImpl(NannyRepository nannyRepository) {
		this.nannyRepository = nannyRepository;
	}

	// Business logic:n services

	// Service #1: find nanny by id
	@Override
	public Nanny findByNannyId(long nannyId) {
		Nanny nanny = nannyRepository.findById(nannyId)
				.orElseThrow(() -> new EntityNotFoundException("Nanny profile not found with id: " + nannyId));
		log.info("Found nanny profile with id: {}", nannyId);
		return nanny;

	}

	// Service find nannies by the city written by user on the search bar
	@Override
	public List<NannyDto> findNanniesByCity(String city) {
		List<Nanny> nannyCity = nannyRepository.findByCity(city);
		log.info("Finding a list of nannies based of the City ");
		return nannyCity.stream().map((Nanny) -> mapToNannyDto(Nanny)).collect(Collectors.toList());
	}

	@Override
	public List<NannyDto> findAllNannies() {
		List<Nanny> nannies = nannyRepository.findAll();
		log.info("Finding a family by id");
		return nannies.stream().map((Nanny) -> mapToNannyDto(Nanny)).collect(Collectors.toList());
	}

	@Override
	public Nanny updateNanny(Long id, Nanny updateNanny) {
		log.info("Updating nanny profile with id: {}", id);

		Optional<Nanny> optionalNanny = nannyRepository.findById(id);

		if (optionalNanny.isPresent()) {
			Nanny existingNanny = optionalNanny.get();

			log.debug("Nanny profile found with id: {}", id);

			// Update
			existingNanny.setName(updateNanny.getName());
			existingNanny.setEmail(updateNanny.getEmail());
			existingNanny.setTelephone(updateNanny.getTelephone());
			existingNanny.setCity(updateNanny.getCity());
			existingNanny.setPostalCode(updateNanny.getPostalCode());
			existingNanny.setAddress(updateNanny.getAddress());
			existingNanny.setServiceFee(updateNanny.getServiceFee());
			existingNanny.setDescription(updateNanny.getDescription());
			existingNanny.setYearsOfExperience(updateNanny.getYearsOfExperience());
			existingNanny.setPhotoUrl(updateNanny.getPhotoUrl());

			// Save the family in the data base
			Nanny savedNanny = nannyRepository.save(existingNanny);

			log.info("Nanny profile updated with id: {}", savedNanny.getId());

			return savedNanny;
		} else {

			throw new EntityNotFoundException("Nanny profile not found with id: " + id);
		}
	}

	private NannyDto mapToNannyDto(Nanny nanny) {
		NannyDto nannyDto = NannyDto.builder()
				.id(nanny.getId())
				.name(nanny.getName())
				.age(nanny.getAge())
				.city(nanny.getCity())
				.postalCode(nanny.getPostalCode())
				.serviceFee(nanny.getServiceFee())
				.description(nanny.getDescription())
				.yearsOfExperience(nanny.getYearsOfExperience())
				.photoUrl(nanny.getPhotoUrl())
				.build();
		return nannyDto;
	}
}

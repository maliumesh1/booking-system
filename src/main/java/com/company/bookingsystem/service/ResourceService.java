package com.company.bookingsystem.service;

import com.company.bookingsystem.dto.ResourceDto;
import com.company.bookingsystem.entity.Resource;
import com.company.bookingsystem.exception.ResourceNotFoundException;
import com.company.bookingsystem.repository.ResourceRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public Page<Resource> getAllResources(Pageable pageable) {
        return resourceRepository.findByActiveTrue(pageable);
    }

    public Resource getResourceById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
    }

    public Resource createResource(ResourceDto resourceDto) {
        Resource resource = Resource.builder()
                .name(resourceDto.getName())
                .type(resourceDto.getType())
                .description(resourceDto.getDescription())
                .capacity(resourceDto.getCapacity())
                .active(resourceDto.getActive())
                .build();

        return resourceRepository.save(resource);
    }

    public Resource updateResource(Long id, ResourceDto resourceDto) {
        Resource resource = getResourceById(id);

        resource.setName(resourceDto.getName());
        resource.setType(resourceDto.getType());
        resource.setDescription(resourceDto.getDescription());
        resource.setCapacity(resourceDto.getCapacity());
        resource.setActive(resourceDto.getActive());

        return resourceRepository.save(resource);
    }

    public void deleteResource(Long id) {
        Resource resource = getResourceById(id);
        resource.setActive(false); // Soft delete
        resourceRepository.save(resource);
    }
}
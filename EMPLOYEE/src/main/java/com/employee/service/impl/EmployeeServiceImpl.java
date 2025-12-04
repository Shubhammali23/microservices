package com.employee.service.impl;

//import com.commomlib.exception.BadRequestException;
//import com.commomlib.exception.ResourceNotFoundException;

//import com.employee.client.AddressClient;

import com.employee.client.AddressClient;
import com.employee.exception.BadRequestException;
import com.employee.exception.ResourceNotFoundException;
import com.employee.model.dto.AddressDto;
import com.employee.model.dto.EmployeeDto;
import com.employee.model.entity.Employee;
import com.employee.respository.EmployeeRepository;
import com.employee.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
//@RequiredArgsConstructor
@Service
public class EmployeeServiceImpl implements EmployeeService {

    // private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final AddressClient addressClient;
    //    @Autowired
    private final RestTemplate restTemplate;
    @Value("${greeting}")
    private String greeting;
    @Value("${common.greeting}")
    private String commonGreeting;
    @Value("${external.fintech.url}")
    private String fintechUrl;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper, AddressClient addressClient, RestTemplate restTemplate) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.addressClient = addressClient;
        this.restTemplate = restTemplate;
    }


    @Override
    public EmployeeDto saveEmployee(EmployeeDto employeeDto) {

        if (employeeDto.getId() != null) {
            throw new BadRequestException("Employee already exists");
        }
//        employeeRepository.save(employeeDto); not able to save this in db bcz its dto so need to covert this in to entity using ObjectMapper

        Employee entity = modelMapper.map(employeeDto, Employee.class);
        //  entity.setCreatedAt(LocalDateTime.now());
        Employee savedEntity = employeeRepository.save(entity);
        return modelMapper.map(savedEntity, EmployeeDto.class);
    }

    @Override
    public EmployeeDto updateEmployee(Long id, EmployeeDto employeeDto) {
        if (id == null || employeeDto.getId() == null) {
            throw new BadRequestException("Please provide employee id");
        }
        if (!Objects.equals(id, employeeDto.getId())) {
            throw new BadRequestException("Id mismatch");
        }
        employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        Employee entity = modelMapper.map(employeeDto, Employee.class);
        //  entity.setUpdatedAt(LocalDateTime.now());
        Employee updatedEmployee = employeeRepository.save(entity);
        return modelMapper.map(updatedEmployee, EmployeeDto.class);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        employeeRepository.delete(employee);
    }

    @Override
    public EmployeeDto getSingleEmployee(Long id) {
        System.out.println("Greeting: " + greeting);
        System.out.println("Common Greeting: " + commonGreeting);
//        try {
//            Thread.sleep(6000);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        List<AddressDto> addresses = new ArrayList<>();
        EmployeeDto dto = modelMapper.map(employee, EmployeeDto.class);
        try {
            addresses = addressClient.getAddressByEmpId(employee.getId());
            dto.setAddress(addresses);
        } catch (Exception e) {
            log.error("Address not found with employee id: {}", employee.getId());
        }
        return dto;
    }

    @Override
    public List<EmployeeDto> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        if (employees.isEmpty()) {
            throw new ResourceNotFoundException("No employees found");
        }

        List<EmployeeDto> employeeDtoList = employees.stream().map(emp -> modelMapper.map(emp, EmployeeDto.class)).toList();
        List<EmployeeDto> response = new ArrayList<>();
        for (EmployeeDto employee : employeeDtoList) {
            List<AddressDto> addresses = new ArrayList<>();
            try {
                //  addresses = addressClient.getAddressByEmpId(employee.getId());
                //employee.setAddress(addresses);
            } catch (Exception e) {
                log.error("Address not found with employee id: {}", employee.getId());
            }
            response.add(employee);
        }
        return response;
    }

    @Override
    public EmployeeDto getEmployeeByEmpCodeAndCompanyName(String empCode, String companyName) {
        Employee employee = employeeRepository.findByEmpCodeAndCompanyName(empCode, companyName).orElseThrow(() ->
                new ResourceNotFoundException("Employee not found with empCode: " + empCode + " and companyName: " + companyName));
        return modelMapper.map(employee, EmployeeDto.class);
    }

    @Override
    public String getFintechData() {
        return restTemplate.getForObject(fintechUrl, String.class);
    }
}

package app.g_agent.contact.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
//import AdministrativeAreaDto
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import app.g_agent.contact.dto.AdministrativeAreaDto;

@FeignClient(name = "reference-data-service")
public interface AdministrativeAreaClient {

    @GetMapping("/reference-data-service/api/v1/administrative-area/get-administrative-areas-by-ids")
    List<AdministrativeAreaDto> getAdministrativeAreasByIds(@RequestParam String locationIds,
            @RequestHeader Map<String, String> headers);
}

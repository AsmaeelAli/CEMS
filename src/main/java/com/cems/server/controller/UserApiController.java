package com.cems.server.controller;

import com.cems.server.model.dto.RegisterResponseDto;
import com.cems.server.model.dto.UpdateProfileRequestDto;
import com.cems.server.model.dto.UserProfileResponseDto;
import com.cems.server.usecase.identity.GetProfileService;
import com.cems.server.usecase.identity.UpdateProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final GetProfileService getProfileService;
    private final UpdateProfileService updateProfileService;

    public UserApiController(UpdateProfileService updateProfileService, GetProfileService getProfileService) {
        this.getProfileService = getProfileService;
        this.updateProfileService = updateProfileService;
    }

    @GetMapping()
    public RegisterResponseDto me(){
        return getProfileService.execute();
    }


    @PatchMapping()
    public UserProfileResponseDto update(@RequestBody @Valid UpdateProfileRequestDto request){
        return updateProfileService.execute(request);
    }



}

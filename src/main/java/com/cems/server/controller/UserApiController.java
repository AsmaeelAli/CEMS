package com.cems.server.controller;

import com.cems.server.model.dto.*;
import com.cems.server.usecase.account.UpdateAccountAliasService;
import com.cems.server.usecase.identity.GetProfileService;
import com.cems.server.usecase.identity.UpdateProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final GetProfileService getProfileService;
    private final UpdateProfileService updateProfileService;
    private final UpdateAccountAliasService updateAccountAliasService;

    public UserApiController(GetProfileService getProfileService,
                             UpdateProfileService updateProfileService,
                             UpdateAccountAliasService updateAccountAliasService) {

        this.updateAccountAliasService = updateAccountAliasService;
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

    @PatchMapping("/alias")
    public AccountResponseDto updateAlias(@Valid @RequestBody UpdateAccountAliasRequestDto request) {
        return updateAccountAliasService.execute(request.alias());
    }

}

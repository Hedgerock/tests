package com.hedgerock.reactive_tests.utils;

import com.hedgerock.reactive_tests.dto.DeveloperDTO;
import com.hedgerock.reactive_tests.dto.UpdateDeveloperDTO;
import com.hedgerock.reactive_tests.entity.DeveloperEntity;

public class DataDTOUtils {
    private DataDTOUtils () {}
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * TRANSIENT
     */

    public static DeveloperDTO getHedgerockTestovichDeveloperDTOTransient() {
        return DeveloperDTO.fromEntity(DataUtils.getHedgerockTestovichTransient());
    }

    public static DeveloperDTO getSlayzerTestovichDeveloperDTOTransient() {
        return DeveloperDTO.fromEntity(DataUtils.getSlayzerTestovichTransient());
    }

    public static DeveloperDTO getThexackiTestovichDeveloperDTOTransient() {
        return DeveloperDTO.fromEntity(DataUtils.getTheXackiTestovichTransient());
    }

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * PERSISTED
     */

    public static DeveloperDTO getHedgerockTestovichDeveloperDTOPersisted() {
        return DeveloperDTO.fromEntity(DataUtils.getHedgerockTestovichPersisted());
    }

    public static DeveloperDTO getSlayzerTestovichDeveloperDTOPersisted() {
        return DeveloperDTO.fromEntity(DataUtils.getSlayzerTestovichPersisted());
    }

    public static DeveloperDTO getThexackiTestovichDeveloperDTOPersisted() {
        return DeveloperDTO.fromEntity(DataUtils.getTheXackiTestovichPersisted());
    }


    public static UpdateDeveloperDTO getUpdateDeveloperDTOPart() {
        return UpdateDeveloperDTO.builder()
                .firstName("new_firstname")
                .lastName("new_lastname")
                .build();
    }

    public static UpdateDeveloperDTO getUpdateDeveloperDTOFull() {
        return UpdateDeveloperDTO.builder()
                .firstName("new_firstname")
                .lastName("new_lastname")
                .email("new_email@gmail.com")
                .speciality("C++")
                .build();
    }

    public static DeveloperEntity getDeveloperEntityUpdated(
            UpdateDeveloperDTO dto, DeveloperEntity entity) {
        DeveloperEntity developer = DeveloperEntity.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .speciality(entity.getSpeciality())
                .status(entity.getStatus())
                .build();

        return dto.updateDeveloper(developer);
    }
}

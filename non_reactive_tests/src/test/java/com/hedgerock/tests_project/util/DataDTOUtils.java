package com.hedgerock.tests_project.util;

import com.hedgerock.tests_project.dto.DeveloperDTO;

public class DataDTOUtils {
    private DataDTOUtils () {}
////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * TRANSIENT
     */

    public static DeveloperDTO getHedgerockTestovichDeveloperDTOTransient() {
        return DeveloperDTO.toDTO(DataUtils.getHedgerockTestovichTransient());
    }

    public static DeveloperDTO getSlayzerTestovichDeveloperDTOTransient() {
        return DeveloperDTO.toDTO(DataUtils.getSlayzerTestovichTransient());
    }

    public static DeveloperDTO getThexackiTestovichDeveloperDTOTransient() {
        return DeveloperDTO.toDTO(DataUtils.getTheXackiTestovichTransient());
    }


////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * PERSISTED
     */

    public static DeveloperDTO getHedgerockTestovichDeveloperDTOPersisted() {
        return DeveloperDTO.toDTO(DataUtils.getHedgerockTestovichPersisted());
    }

    public static DeveloperDTO getSlayzerTestovichDeveloperDTOPersisted() {
        return DeveloperDTO.toDTO(DataUtils.getSlayzerTestovichPersisted());
    }

    public static DeveloperDTO getThexackiTestovichDeveloperDTOPersisted() {
        return DeveloperDTO.toDTO(DataUtils.getTheXackiTestovichPersisted());
    }

}

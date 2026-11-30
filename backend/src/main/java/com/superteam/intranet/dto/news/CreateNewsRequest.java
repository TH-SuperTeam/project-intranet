package com.superteam.intranet.dto.news;

import com.superteam.intranet.model.news.TargetAudience;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

//En record genererar automatiskt:
//- En konstruktor som tar emot alla fält.
//- Accessormetoder för att läsa värdena.
//- equals(), hashCode() och toString().

public record CreateNewsRequest(
        @NotBlank
        @Size(max = 255)
        String title,

        @NotBlank
        String content,

        @NotEmpty(message = "Minst en målgrupp måste väljas")
        Set<TargetAudience> targetAudience,

        @Size(max = 500)
        String newsImageUrl
) {}
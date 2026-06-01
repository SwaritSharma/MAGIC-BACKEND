package com.magic.backend.diary.mapper;

import com.magic.backend.diary.dto.DiaryCalendarResponse;
import com.magic.backend.diary.dto.DiaryEntryResponse;
import com.magic.backend.diary.entity.DiaryEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = {com.magic.backend.music.mapper.MusicMapper.class})
public interface DiaryMapper {

    @Mapping(source = "author.id", target = "authorId")
    @Mapping(source = "tags", target = "tags", qualifiedByName = "stringToList")
    @Mapping(source = "favorite", target = "isFavorite")
    DiaryEntryResponse toResponse(DiaryEntry entry);

    DiaryCalendarResponse toCalendarResponse(DiaryEntry entry);

    @Named("stringToList")
    default List<String> stringToList(String tags) {
        if (tags == null || tags.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
    }

    default String listToString(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return tags.stream()
                .filter(t -> t != null && !t.trim().isEmpty())
                .collect(Collectors.joining(","));
    }
}

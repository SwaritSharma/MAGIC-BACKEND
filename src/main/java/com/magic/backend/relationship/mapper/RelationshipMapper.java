package com.magic.backend.relationship.mapper;

import com.magic.backend.relationship.dto.MembershipResponse;
import com.magic.backend.relationship.dto.RelationshipResponse;
import com.magic.backend.relationship.entity.Membership;
import com.magic.backend.relationship.entity.Relationship;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RelationshipMapper {

    RelationshipResponse toResponse(Relationship relationship);

    @Mapping(source = "relationship.id", target = "relationshipId")
    @Mapping(source = "user.id", target = "userId")
    MembershipResponse toMembershipResponse(Membership membership);
}

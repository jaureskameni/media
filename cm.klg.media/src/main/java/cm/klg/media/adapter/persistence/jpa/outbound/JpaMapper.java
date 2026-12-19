package cm.klg.media.adapter.persistence.jpa.outbound;

import cm.klg.common.base.domain.CreatedAt;
import cm.klg.media.domain.document.Document;
import cm.klg.media.domain.document.DocumentId;
import cm.klg.media.domain.document.DocumentName;
import cm.klg.media.domain.document.DocumentSize;
import cm.klg.media.domain.document.DocumentStatus;
import cm.klg.media.domain.document.DocumentType;
import cm.klg.media.domain.document.DocumentVisibility;
import org.jspecify.annotations.NonNull;
import org.mapstruct.BeanMapping;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface JpaMapper {

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "id", source = "id.value")
  @Mapping(target = "size", source = "size.value")
  @Mapping(target = "name", source = "name.value")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "visibility", source = "visibility")
  @Mapping(target = "type", source = "type")
  @Mapping(target = "createdAt", source = "createdAt.value")
  DocumentJpa toDocumentJpa(Document document);

  default Document toDocumentDomain(DocumentJpa jpa) {
    return new Document(
        DocumentId.from(jpa.getId()),
        DocumentName.from(jpa.getName()),
        DocumentSize.from(jpa.getSize()),
        DocumentVisibility.valueOf(jpa.getVisibility()),
        DocumentType.valueOf(jpa.getType()),
        DocumentStatus.valueOf(jpa.getStatus()),
        CreatedAt.from(jpa.getCreatedAt()));
  }

  @BeanMapping(ignoreByDefault = true)
  @Mapping(target = "id", source = "id.value")
  @Mapping(target = "size", source = "size.value")
  @Mapping(target = "name", source = "name.value")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "visibility", source = "visibility")
  @Mapping(target = "type", source = "type")
  @Mapping(target = "createdAt", source = "createdAt.value")
  void toDocumentJpa(@MappingTarget DocumentJpa documentJpa, @NonNull Document document);
}

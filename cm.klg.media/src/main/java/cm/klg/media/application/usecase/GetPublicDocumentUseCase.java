package cm.klg.media.application.usecase;

import cm.klg.media.application.outbound.DocumentRepository;
import cm.klg.media.application.outbound.DocumentStorageRepository;
import cm.klg.media.domain.document.Document;
import cm.klg.media.domain.document.DocumentAccessDeniedException;
import cm.klg.media.domain.document.DocumentId;
import cm.klg.media.domain.document.DocumentStatus;
import cm.klg.media.domain.document.DocumentVisibility;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetPublicDocumentUseCase {
  private final DocumentRepository documentRepository;
  private final DocumentStorageRepository documentStorageRepository;

  public Response execute(DocumentId id) {
    var document = documentRepository.load(id);
    if (document.getVisibility() != DocumentVisibility.PUBLIC
        || document.getStatus() != DocumentStatus.ACTIVE) {
      throw new DocumentAccessDeniedException();
    }
    return new Response(document, documentStorageRepository.load(document));
  }

  public record Response(Document metadata, InputStream content) {}
}

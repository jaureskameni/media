package cm.klg.media.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.media.application.outbound.DocumentRepository;
import cm.klg.media.application.outbound.DocumentStorageRepository;
import cm.klg.media.domain.document.Document;
import cm.klg.media.domain.document.DocumentAccessDeniedException;
import cm.klg.media.domain.document.DocumentName;
import cm.klg.media.domain.document.DocumentSize;
import cm.klg.media.domain.document.DocumentType;
import cm.klg.media.domain.document.DocumentVisibility;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetPublicDocumentUseCaseTest {

  @Mock private DocumentRepository documentRepository;
  @Mock private DocumentStorageRepository documentStorageRepository;

  @InjectMocks private GetPublicDocumentUseCase objectUnderTest;

  @Test
  void execute_shouldLoadContent_whenDocumentIsActiveAndPublic() {
    var document = document(DocumentVisibility.PUBLIC);
    var content = new ByteArrayInputStream(new byte[] {1, 2, 3});
    when(documentRepository.load(document.getId())).thenReturn(document);
    when(documentStorageRepository.load(document)).thenReturn(content);

    var response = objectUnderTest.execute(document.getId());

    assertThat(response.metadata()).isSameAs(document);
    assertThat(response.content()).isSameAs(content);
    verify(documentStorageRepository).load(document);
  }

  @Test
  void execute_shouldRejectPrivateDocument_withoutLoadingItsContent() {
    var document = document(DocumentVisibility.PRIVATE);
    when(documentRepository.load(document.getId())).thenReturn(document);

    assertThatThrownBy(() -> objectUnderTest.execute(document.getId()))
        .isInstanceOf(DocumentAccessDeniedException.class);

    verify(documentStorageRepository, never()).load(document);
  }

  @Test
  void execute_shouldRejectDeletedPublicDocument_withoutLoadingItsContent() {
    var document = document(DocumentVisibility.PUBLIC);
    document.markAsDeleted();
    when(documentRepository.load(document.getId())).thenReturn(document);

    assertThatThrownBy(() -> objectUnderTest.execute(document.getId()))
        .isInstanceOf(DocumentAccessDeniedException.class);

    verify(documentStorageRepository, never()).load(document);
  }

  private static Document document(DocumentVisibility visibility) {
    return Document.of(
        DocumentName.from("image.jpg"), DocumentSize.from(3), visibility, DocumentType.IMAGE_JPEG);
  }
}

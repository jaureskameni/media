package cm.klg.media.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cm.klg.media.application.outbound.DocumentRepository;
import cm.klg.media.application.outbound.DocumentStorageRepository;
import cm.klg.media.domain.document.Document;
import cm.klg.media.domain.document.DocumentName;
import cm.klg.media.domain.document.DocumentSize;
import cm.klg.media.domain.document.DocumentType;
import cm.klg.media.domain.document.DocumentVisibility;
import java.io.ByteArrayInputStream;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetAllDocumentsUseCaseTest {

  @Mock private DocumentRepository documentRepository;
  @Mock private DocumentStorageRepository documentStorageRepository;

  @InjectMocks private GetAllDocumentsUseCase objectUnderTest;

  @Test
  void execute_shouldReturnMetadataAndContentForEveryDocument() {
    var firstDocument = document("first.jpg");
    var secondDocument = document("second.jpg");
    var documents = List.of(firstDocument, secondDocument);
    var firstContent = new ByteArrayInputStream(new byte[] {1});
    var secondContent = new ByteArrayInputStream(new byte[] {2});
    when(documentRepository.loadAll()).thenReturn(documents);
    when(documentStorageRepository.load(firstDocument)).thenReturn(firstContent);
    when(documentStorageRepository.load(secondDocument)).thenReturn(secondContent);

    var responses = objectUnderTest.execute();

    assertThat(responses)
        .containsExactly(
            new GetAllDocumentsUseCase.Response(firstDocument, firstContent),
            new GetAllDocumentsUseCase.Response(secondDocument, secondContent));
    verify(documentStorageRepository).load(firstDocument);
    verify(documentStorageRepository).load(secondDocument);
  }

  @Test
  void execute_shouldReturnEmptyList_whenNoDocumentsExist() {
    when(documentRepository.loadAll()).thenReturn(List.of());

    assertThat(objectUnderTest.execute()).isEmpty();
  }

  private static Document document(String name) {
    return Document.of(
        DocumentName.from(name),
        DocumentSize.from(1),
        DocumentVisibility.PUBLIC,
        DocumentType.IMAGE_JPEG);
  }
}

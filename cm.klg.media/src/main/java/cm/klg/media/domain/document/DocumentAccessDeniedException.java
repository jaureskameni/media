package cm.klg.media.domain.document;

import static cm.klg.media.domain.exception.MediaErrorCode.MEDIA_404_001;

import cm.klg.common.base.exception.DomainException;

/** Deliberately indistinguishable from a missing document to avoid leaking private IDs. */
public class DocumentAccessDeniedException extends DomainException {
  public DocumentAccessDeniedException() {
    super(MEDIA_404_001);
  }
}

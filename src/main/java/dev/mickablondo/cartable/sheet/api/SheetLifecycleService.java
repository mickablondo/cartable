package dev.mickablondo.cartable.sheet.api;

import java.util.UUID;

public interface SheetLifecycleService {

	void revokeVerification(UUID sheetId);

	void delete(UUID sheetId);

}

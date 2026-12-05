package dev.mickablondo.cartable.sheet.internal.generation.configuration;

import dev.mickablondo.cartable.course.model.Subject;

record SheetVariantKey(Subject subject, String sheetType) {
}

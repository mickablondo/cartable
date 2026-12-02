package dev.mickablondo.cartable.course.internal.reading;

interface VisionTextClient {

	String transcribe(String prompt, byte[] image, String mediaType);

}

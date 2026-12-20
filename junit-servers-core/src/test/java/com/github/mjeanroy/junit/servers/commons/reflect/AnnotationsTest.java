/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2014-2023 <mickael.jeanroy@gmail.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.github.mjeanroy.junit.servers.commons.reflect;

import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AnnotationsTest {

	@Test
	void it_should_find_annotation_on_class() {
		Class<TestClassWithAnnotation> klass = TestClassWithAnnotation.class;
		TestAnnotation annotation = Annotations.findAnnotation(klass, TestAnnotation.class);

		assertThat(annotation).isNotNull();
		assertThat(annotation.value()).isEqualTo(1);
	}

	@Test
	void it_should_find_annotation_on_super_class() {
		Class<TestChildClassWithAnnotation> klass = TestChildClassWithAnnotation.class;
		TestAnnotation annotation = Annotations.findAnnotation(klass, TestAnnotation.class);

		assertThat(annotation).isNotNull();
		assertThat(annotation.value()).isEqualTo(1);
	}

	@Test
	void it_should_find_annotation_on_interface() {
		Class<TestClassImplementingAnnotatedInterface> klass = TestClassImplementingAnnotatedInterface.class;
		TestAnnotation annotation = Annotations.findAnnotation(klass, TestAnnotation.class);

		assertThat(annotation).isNotNull();
		assertThat(annotation.value()).isEqualTo(2);
	}

	@Test
	void it_should_find_annotation_on_meta_annotation() {
		Class<TestClassWithMetaAnnotation> klass = TestClassWithMetaAnnotation.class;
		TestAnnotation annotation = Annotations.findAnnotation(klass, TestAnnotation.class);

		assertThat(annotation).isNotNull();
		assertThat(annotation.value()).isEqualTo(3);
	}

	@Test
	void it_should_check_if_annotation_is_present_on_field() {
		assertThat(Annotations.isAnnotationPresent((Field) null, TestAnnotation.class)).isFalse();
		assertThat(Annotations.isAnnotationPresent(field("field1"), TestAnnotation.class)).isTrue();
		assertThat(Annotations.isAnnotationPresent(field("field2"), TestAnnotation.class)).isFalse();
		assertThat(Annotations.isAnnotationPresent(field("field3"), TestAnnotation.class)).isTrue();
	}

	@Test
	void it_should_check_if_annotation_is_present_on_method() {
		assertThat(Annotations.isAnnotationPresent((Method) null, TestAnnotation.class)).isFalse();
		assertThat(Annotations.isAnnotationPresent(method("method1"), TestAnnotation.class)).isTrue();
		assertThat(Annotations.isAnnotationPresent(method("method2"), TestAnnotation.class)).isFalse();
	}

	@Test
	public void it_should_find_annotation_on_field() {
		assertThat(Annotations.findAnnotation(field("field1"), TestAnnotation.class)).isNotNull();
		assertThat(Annotations.findAnnotation(field("field3"), TestAnnotation.class)).isNotNull();
	}

	@Test
	public void it_should_find_all_annotations_on_field() {
		Field field = field("field3");
		List<Annotation> annotations = new ArrayList<>(Annotations.findAnnotations(field));
		assertThat(annotations).hasSize(2);
		assertThat(annotations.get(0).annotationType()).isEqualTo(TestMetaAnnotation.class);
		assertThat(annotations.get(1).annotationType()).isEqualTo(TestAnnotation.class);
	}

	@Test
	void it_should_find_annotations_on_field_with_self_annotated_annotation() {
		Field field = field("field4");
		assertThat(Annotations.findAnnotation(field, TestAnnotation.class)).isNull();
		assertThat(Annotations.findAnnotations(field))
			.extracting(Annotation::annotationType)
			.containsExactly(TestSelfAnnotatedAnnotation.class);
	}

	@Test
	void it_should_find_annotation_through_cyclic_meta_annotations() {
		Field field = field("field5");

		TestAnnotation annotation = Annotations.findAnnotation(field, TestAnnotation.class);
		assertThat(annotation).isNotNull();
		assertThat(annotation.value()).isEqualTo(7);

		assertThat(Annotations.findAnnotations(field))
			.extracting(Annotation::annotationType)
			.containsExactlyInAnyOrder(TestCyclicAnnotationA.class, TestCyclicAnnotationB.class, TestAnnotation.class);
	}

	@Test
	void it_should_find_annotation_on_class_through_cyclic_meta_annotations() {
		TestAnnotation annotation = Annotations.findAnnotation(TestClassWithCyclicMetaAnnotation.class, TestAnnotation.class);
		assertThat(annotation).isNotNull();
		assertThat(annotation.value()).isEqualTo(7);
	}

	private static Field field(String name) {
		try {
			return TestClass.class.getDeclaredField(name);
		}
		catch (Exception ex) {
			throw new AssertionError(ex);
		}
	}

	private static Method method(String name) {
		try {
			return TestClass.class.getDeclaredMethod(name);
		}
		catch (Exception ex) {
			throw new AssertionError(ex);
		}
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD})
	@Documented
	@Inherited
	private @interface TestAnnotation {
		int value();
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD})
	@Documented
	@Inherited
	@TestAnnotation(3)
	private @interface TestMetaAnnotation {
	}

	/// An annotation annotated with itself.
	@Retention(RetentionPolicy.RUNTIME)
	@Target({ElementType.TYPE, ElementType.FIELD})
	@TestSelfAnnotatedAnnotation
	private @interface TestSelfAnnotatedAnnotation {
	}

	/// Annotation annotated with [TestCyclicAnnotationB], itself annotated with this annotation.
	@Retention(RetentionPolicy.RUNTIME)
	@Target({ElementType.TYPE, ElementType.FIELD})
	@TestCyclicAnnotationB
	@TestAnnotation(7)
	private @interface TestCyclicAnnotationA {
	}

	/// Annotation annotated with [TestCyclicAnnotationA], itself annotated with this annotation.
	@Retention(RetentionPolicy.RUNTIME)
	@Target({ElementType.TYPE, ElementType.FIELD})
	@TestCyclicAnnotationA
	private @interface TestCyclicAnnotationB {
	}

	@TestCyclicAnnotationB
	private static class TestClassWithCyclicMetaAnnotation {
	}

	@TestAnnotation(1)
	private static class TestClassWithAnnotation {
	}

	private static class TestChildClassWithAnnotation extends TestClassWithAnnotation {
	}

	@TestAnnotation(2)
	private interface TestInterfaceWithAnnotation {
	}

	private static class TestClassImplementingAnnotatedInterface implements TestInterfaceWithAnnotation {
	}

	@TestMetaAnnotation
	private static class TestClassWithMetaAnnotation {
	}

	@SuppressWarnings("unused")
	private static class TestClass {
		@TestAnnotation(5)
		private static int field1;

		private static int field2;

		@TestMetaAnnotation
		private static int field3;

		@TestSelfAnnotatedAnnotation
		private static int field4;

		@TestCyclicAnnotationB
		private static int field5;

		@TestAnnotation(6)
		private static int method1() {
			return 0;
		}

		private static int method2() {
			return 0;
		}
	}
}

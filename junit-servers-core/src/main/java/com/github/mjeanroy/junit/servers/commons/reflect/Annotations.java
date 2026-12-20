/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2014-2026 <mickael.jeanroy@gmail.com>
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

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;
import static java.util.Collections.unmodifiableList;
import static java.util.Collections.unmodifiableSet;

/// Static annotation utilities.
///
/// **Internal API**: these methods are part of the internal API and may be removed, have their signature change,
/// or have their access level decreased from public to protected, package, or private in future versions without notice.
public final class Annotations {

	/// The list of packages that should not be scanned for meta-annotations (since these packages cannot
	/// contain Junit-Servers annotations).
	private static final List<String> BLACKLISTED_PACKAGES = asList(
		"java.lang.",
		"org.junit."
	);

	// Ensure non instantiation.
	private Annotations() {
	}

	/// Check if annotation is present on given field.
	///
	/// @param field The field.
	/// @param annotationClass The annotation to check.
	/// @return `true` if annotation is present, `false` otherwise.
	static boolean isAnnotationPresent(Field field, Class<? extends Annotation> annotationClass) {
		return field != null && findAnnotation(field, annotationClass) != null;
	}

	/// Check if annotation is present on given method.
	///
	/// @param method The method.
	/// @param annotationClass The annotation to check.
	/// @return `true` if annotation is present, `false` otherwise.
	static boolean isAnnotationPresent(Method method, Class<? extends Annotation> annotationClass) {
		return method != null && method.isAnnotationPresent(annotationClass);
	}

	/// Find **all** annotations on given field, including meta-annotations (annotations declared
	/// in `java.lang` or `org.junit` packages are ignored).
	///
	/// @param field The field.
	/// @return All found annotations.
	public static Collection<Annotation> findAnnotations(Field field) {
		return findAnnotationOn(field, new HashSet<>());
	}

	/// Find expected annotation on class, or a class in the hierarchy: the annotation is searched on the class
	/// itself (directly present or as a meta-annotation), then on its interfaces, its superclasses and its
	/// enclosing classes.
	///
	/// @param klass Class.
	/// @param annotationClass Annotation class to look for.
	/// @param <T> Type of annotation.
	/// @return Annotation if found, `null` otherwise.
	public static <T extends Annotation> T findAnnotation(Class<?> klass, Class<T> annotationClass) {
		Collection<T> annotations = findAnnotationOn(klass, annotationClass, new HashSet<>());
		return annotations.isEmpty() ? null : annotations.iterator().next();
	}

	/// Find expected annotation on given field (directly present or as a meta-annotation).
	///
	/// @param field Field.
	/// @param annotationClass Annotation class to look for.
	/// @param <T> Type of annotation.
	/// @return Annotation if found, `null` otherwise.
	public static <T extends Annotation> T findAnnotation(Field field, Class<T> annotationClass) {
		Collection<T> annotations = findAnnotationOn(field, annotationClass, new HashSet<>());
		return annotations.isEmpty() ? null : annotations.iterator().next();
	}

	/// Find all expected annotations on given element.
	///
	/// @param element Annotated element.
	/// @param annotationClass Annotation class to look for.
	/// @param visited The elements already scanned, used to stop on cycles (for example, an annotation
	///                annotated with itself): an element is scanned at most once.
	/// @param <T> Type of annotation.
	/// @return Found annotations, empty if none is found.
	private static <T extends Annotation> Collection<T> findAnnotationOn(AnnotatedElement element, Class<T> annotationClass, Set<AnnotatedElement> visited) {
		final List<T> results = new ArrayList<>();

		if (element == null || !visited.add(element)) {
			return emptyList();
		}

		// Is it directly present?
		if (element.isAnnotationPresent(annotationClass)) {
			results.add(element.getAnnotation(annotationClass));
		}

		// Search for meta-annotation
		for (Annotation candidate : element.getAnnotations()) {
			Class<? extends Annotation> candidateAnnotationType = candidate.annotationType();
			if (shouldScan(candidateAnnotationType)) {
				Collection<T> subResults = findAnnotationOn(candidateAnnotationType, annotationClass, visited);
				if (!subResults.isEmpty()) {
					results.add(subResults.iterator().next());
				}
			}
		}

		if (element instanceof Class) {
			Class<?> klass = (Class<?>) element;

			// Look on interfaces.
			for (Class<?> intf : klass.getInterfaces()) {
				if (shouldScan(intf)) {
					final Collection<T> subResults = findAnnotationOn(intf, annotationClass, visited);
					if (!subResults.isEmpty()) {
						results.addAll(subResults);
					}
				}
			}

			// Go up in the class hierarchy.
			Class<?> superClass = klass.getSuperclass();
			if (shouldScan(superClass)) {
				final Collection<T> subResults = findAnnotationOn(superClass, annotationClass, visited);
				if (!subResults.isEmpty()) {
					results.addAll(subResults);
				}
			}

			// Search in outer class.
			Class<?> declaringClass = klass.getDeclaringClass();
			if (shouldScan(declaringClass)) {
				final Collection<T> subResults = findAnnotationOn(declaringClass, annotationClass, visited);
				if (!subResults.isEmpty()) {
					results.addAll(subResults);
				}
			}
		}

		return unmodifiableList(results);
	}

	/// Find **all** annotations on given element.
	///
	/// @param element Annotated element.
	/// @param visited The elements already scanned, used to stop on cycles (for example, an annotation
	///                annotated with itself): an element is scanned at most once.
	/// @return Found annotations, empty if none is found.
	private static Collection<Annotation> findAnnotationOn(AnnotatedElement element, Set<AnnotatedElement> visited) {
		if (element == null || !visited.add(element)) {
			return emptySet();
		}

		Collection<Annotation> elementAnnotations = findWhitelistedElementAnnotations(element);

		Set<Annotation> results = new LinkedHashSet<>(elementAnnotations);

		// Search for meta-annotation
		for (Annotation candidate : elementAnnotations) {
			Class<? extends Annotation> candidateAnnotationType = candidate.annotationType();
			if (shouldScan(candidateAnnotationType)) {
				results.addAll(findAnnotationOn(candidateAnnotationType, visited));
			}
		}

		if (element instanceof Class) {
			Class<?> klass = (Class<?>) element;

			// Look on interfaces.
			for (Class<?> intf : klass.getInterfaces()) {
				if (shouldScan(intf)) {
					results.addAll(findAnnotationOn(intf, visited));
				}
			}

			// Go up in the class hierarchy.
			Class<?> superClass = klass.getSuperclass();
			if (shouldScan(superClass)) {
				results.addAll(findAnnotationOn(superClass, visited));
			}

			// Search in outer class.
			Class<?> declaringClass = klass.getDeclaringClass();
			if (shouldScan(declaringClass)) {
				results.addAll(findAnnotationOn(declaringClass, visited));
			}
		}

		return unmodifiableSet(results);
	}

	/// Find all "whitelisted" annotations for given element.
	///
	/// @param annotatedElement The target element.
	/// @return All found annotations.
	private static Collection<Annotation> findWhitelistedElementAnnotations(AnnotatedElement annotatedElement) {
		final Annotation[] annotations = annotatedElement.getAnnotations();
		final List<Annotation> whitelistedAnnotations = new ArrayList<>(annotations.length);

		for (Annotation annotation : annotations) {
			final Class<? extends Annotation> annotationType = annotation.annotationType();
			if (shouldScan(annotationType)) {
				whitelistedAnnotations.add(annotation);
			}
		}

		return whitelistedAnnotations;
	}

	/// Check if it is worth scanning this element (i.e. there is a chance to find useful
	/// annotations).
	///
	/// @param elementType The element class type.
	/// @return `true` if element should be scanned, `false` otherwise.
	private static boolean shouldScan(Class<?> elementType) {
		if (elementType == null) {
			return false;
		}

		String name = elementType.getName();

		for (String pkg : BLACKLISTED_PACKAGES) {
			if (name.startsWith(pkg)) {
				return false;
			}
		}

		return true;
	}
}

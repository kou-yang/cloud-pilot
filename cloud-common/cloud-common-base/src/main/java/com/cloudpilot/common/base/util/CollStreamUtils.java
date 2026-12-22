package com.cloudpilot.common.base.util;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Stream 流常用操作工具类
 */
public class CollStreamUtils {

    public static <T, R> List<R> toList(Collection<T> collection, Function<? super T, ? extends R> function) {
        return nullDefaultEmpty(collection).stream().map(function).collect(Collectors.toList());
    }

    public static <T> List<T> toList(Collection<T> collection, Consumer<? super T> action) {
        return nullDefaultEmpty(collection).stream().peek(action).collect(Collectors.toList());
    }

    public static <T, R> List<R> toDistinctList(Collection<T> collection, Function<? super T, ? extends R> function) {
        return nullDefaultEmpty(collection).stream().map(function).distinct().collect(Collectors.toList());
    }

    public static <T, K, U> Map<K, U> toMap(Collection<T> collection, Function<? super T, ? extends K> keyMapper,
                                            Function<? super T, ? extends U> valueMapper) {
        return nullDefaultEmpty(collection).stream().collect(Collectors.toMap(keyMapper, valueMapper));
    }

    public static <T, K, U> Map<K, U> toMap(Collection<T> collection, Function<? super T, ? extends K> keyMapper,
                                            Function<? super T, ? extends U> valueMapper,
                                            BinaryOperator<U> mergeFunction) {
        return nullDefaultEmpty(collection).stream().collect(Collectors.toMap(keyMapper, valueMapper, mergeFunction));
    }

    public static <T, R> Set<R> toSet(Collection<T> collection, Function<? super T, ? extends R> function) {
        return nullDefaultEmpty(collection).stream().map(function).collect(Collectors.toSet());
    }

    public static <T> List<T> filterList(Collection<T> collection, Predicate<? super T> predicate) {
        return nullDefaultEmpty(collection).stream().filter(predicate).collect(Collectors.toList());
    }

    public static <T> Set<T> filterSet(Collection<T> collection, Predicate<? super T> predicate) {
        return nullDefaultEmpty(collection).stream().filter(predicate).collect(Collectors.toSet());
    }

    public static <T, R> List<R> filterThenToList(Collection<T> collection, Predicate<? super T> predicate,
                                                  Function<? super T, ? extends R> function) {
        return nullDefaultEmpty(collection).stream().filter(predicate).map(function).collect(Collectors.toList());
    }

    public static <T, K, U> Map<K, U> filterThenToMap(Collection<T> collection, Predicate<? super T> predicate,
                                                      Function<? super T, ? extends K> keyMapper,
                                                      Function<? super T, ? extends U> valueMapper) {
        return nullDefaultEmpty(collection).stream().filter(predicate)
                .collect(Collectors.toMap(keyMapper, valueMapper));
    }

    public static <T, K, U> Map<K, U> filterThenToMap(Collection<T> collection, Predicate<? super T> predicate,
                                                      Function<? super T, ? extends K> keyMapper,
                                                      Function<? super T, ? extends U> valueMapper,
                                                      BinaryOperator<U> mergeFunction) {
        return nullDefaultEmpty(collection).stream().filter(predicate)
                .collect(Collectors.toMap(keyMapper, valueMapper, mergeFunction));
    }

    public static <T, R> Set<R> filterThenToSet(Collection<T> collection, Predicate<? super T> predicate,
                                                Function<? super T, ? extends R> function) {
        return nullDefaultEmpty(collection).stream().filter(predicate).map(function).collect(Collectors.toSet());
    }

    public static <T, K> Map<K, List<T>> groupBy(Collection<T> collection, Function<? super T, ? extends K> classifier) {
        return nullDefaultEmpty(collection).stream().collect(Collectors.groupingBy(classifier));
    }

    public static <T> Integer sumInt(Collection<T> collection, ToIntFunction<? super T> mapper) {
        return nullDefaultEmpty(collection).stream().mapToInt(mapper).filter(Objects::nonNull).sum();
    }

    public static <T> Long sumLong(Collection<T> collection, ToLongFunction<? super T> mapper) {
        return nullDefaultEmpty(collection).stream().mapToLong(mapper).filter(Objects::nonNull).sum();
    }

    public static <T> Double sumDouble(Collection<T> collection, ToDoubleFunction<? super T> mapper) {
        return nullDefaultEmpty(collection).stream().mapToDouble(mapper).filter(Objects::nonNull).sum();
    }

    public static <T> BigDecimal sumBigDecimal(Collection<T> collection, Function<? super T, BigDecimal> mapper) {
        return nullDefaultEmpty(collection).stream().map(mapper).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static <T, U extends Comparable<? super U>> List<T> sortAsc(List<T> list,
                                                                       Function<? super T, ? extends U> keyExtractor) {
        return nullDefaultEmpty(list).stream().sorted(Comparator.comparing(keyExtractor)).collect(Collectors.toList());
    }

    public static <T, U extends Comparable<? super U>> List<T> sortDesc(List<T> list,
                                                                        Function<? super T, ? extends U> keyExtractor) {
        return nullDefaultEmpty(list).stream().sorted(Comparator.comparing(keyExtractor).reversed())
                .collect(Collectors.toList());
    }

    @SafeVarargs
    public static <T> List<T> mergeCollection(Collection<T>... collections) {
        return Stream.of(collections).flatMap(Collection::stream).collect(Collectors.toList());
    }

    @SafeVarargs
    public static <T> List<T> leftMergeCollection(Function<? super T, ?> function, Collection<T>... collections) {
        return merge(function, (o1, o2) -> o1, collections);
    }

    @SafeVarargs
    public static <T> List<T> rightMergeCollection(Function<? super T, ?> function, Collection<T>... collections) {
        return merge(function, (o1, o2) -> o2, collections);
    }

    public static <T> List<T> interceptCollection(Collection<T> collection, long start, long size) {
        return nullDefaultEmpty(collection).stream().skip(start).limit(size).collect(Collectors.toList());
    }

    public static <T> String join(Collection<T> collection, Function<T, String> function, CharSequence delimiter,
                                  CharSequence prefix, CharSequence suffix) {
        return nullDefaultEmpty(collection).stream().map(function).collect(Collectors.joining(delimiter, prefix, suffix));
    }

    public static <T> String join(Collection<T> collection, Function<T, String> function, CharSequence delimiter) {
        return nullDefaultEmpty(collection).stream().map(function).collect(Collectors.joining(delimiter));
    }

    public static <T> T findFirst(Collection<T> collection) {
        return nullDefaultEmpty(collection).stream().findFirst().orElse(null);
    }

    public static <T> T findLast(Collection<T> collection) {
        return nullDefaultEmpty(collection).stream().reduce((first, second) -> second).orElse(null);
    }

    private static <T> Collection<T> nullDefaultEmpty(Collection<T> list) {
        return Optional.ofNullable(list).orElse(Collections.emptyList());
    }

    @SafeVarargs
    private static <T> Stream<T> toStream(T... t) {
        return Stream.of(t);
    }

    @SafeVarargs
    private static <T> List<T> merge(Function<? super T, ?> function, BinaryOperator<T> mergeFunction,
                                     Collection<T>... collections) {
        return new ArrayList<>(toStream(collections)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(function, Function.identity(), mergeFunction))
                .values());
    }
}

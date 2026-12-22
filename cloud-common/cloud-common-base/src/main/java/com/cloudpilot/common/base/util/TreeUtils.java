package com.cloudpilot.common.base.util;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.function.Function;

/**
 * 树形结构工具类
 */
public class TreeUtils {

    /**
     * 设置子节点的函数式接口
     */
    @FunctionalInterface
    public interface ChildrenSetter<T> {
        void setChildren(T parent, T child);
    }

    /**
     * 将列表转换为树形结构（默认子节点名称为 children）
     * 支持任意节点开始构建
     */
    public static <T, K> List<T> translate(List<T> list, Function<T, K> idGetter, Function<T, K> parentIdGetter) {
        return translate(list, idGetter, parentIdGetter, new DefaultChildrenSetter<>());
    }

    /**
     * 将列表转换为树形结构
     */
    public static <T, K> List<T> translate(List<T> list, Function<T, K> idGetter, Function<T, K> parentIdGetter,
                                           ChildrenSetter<T> childrenSetter) {
        Map<K, T> nodeMap = CollStreamUtils.toMap(list, idGetter, Function.identity());
        List<T> rootNodes = new ArrayList<>();
        for (T node : list) {
            K parentId = parentIdGetter.apply(node);
            if (Objects.isNull(parentId) || !nodeMap.containsKey(parentId)) {
                rootNodes.add(node);
            } else {
                T parentNode = nodeMap.get(parentId);
                if (Objects.nonNull(parentNode)) {
                    childrenSetter.setChildren(parentNode, node);
                }
            }
        }
        return rootNodes;
    }

    /**
     * 查找指定节点及其子节点（BFS）
     */
    public static <T, K> List<T> getChildrenAndSelf(List<T> list, Collection<K> ids,
                                                    Function<T, K> idGetter, Function<T, K> parentIdGetter) {
        if (CollectionUtils.isEmpty(list) || CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        Set<T> result = new HashSet<>();
        Map<K, T> nodeMap = new HashMap<>(list.size());
        Map<K, List<T>> childrenMap = new HashMap<>();
        list.forEach(node -> {
            K id = idGetter.apply(node);
            nodeMap.put(id, node);

            K parentId = parentIdGetter.apply(node);
            childrenMap
                    .computeIfAbsent(parentId, k -> new ArrayList<>())
                    .add(node);
        });
        Queue<K> queue = new LinkedList<>(ids);
        while (!queue.isEmpty()) {
            K currentId = queue.poll();
            T currentNode = nodeMap.get(currentId);
            if (currentNode != null && result.add(currentNode)) {
                List<T> children = childrenMap.getOrDefault(currentId, Collections.emptyList());
                children.forEach(child -> queue.offer(idGetter.apply(child)));
            }
        }
        return new ArrayList<>(result);
    }

    /**
     * 给定目标节点 ID，从扁平列表中找到从根节点到目标节点的路径
     */
    public static <T, K> List<T> getPathFromList(List<T> list, K targetId,
                                                 Function<T, K> idGetter, Function<T, K> parentIdGetter) {
        if (CollectionUtils.isEmpty(list) || Objects.isNull(targetId)) {
            return Collections.emptyList();
        }
        Map<K, T> nodeMap = CollStreamUtils.toMap(list, idGetter, Function.identity());
        List<T> pathReversed = new ArrayList<>();
        K currentId = targetId;
        while (currentId != null) {
            T node = nodeMap.get(currentId);
            if (node == null) {
                Collections.reverse(pathReversed);
                return pathReversed;
            }
            pathReversed.add(node);
            currentId = parentIdGetter.apply(node);
        }
        Collections.reverse(pathReversed);
        return pathReversed;
    }

    /**
     * 构建节点全路径对应的 id Map
     */
    public static <T> Map<String, String> buildFullPath2IdMap(
            List<T> nodes,
            Function<T, String> idGetter,
            Function<T, String> parentIdGetter,
            Function<T, String> nameGetter,
            String rootParentId,
            String delimiter) {
        Map<String, T> idToNodeMap = CollStreamUtils.toMap(nodes, idGetter, Function.identity());
        return CollStreamUtils.toMap(nodes,
                node -> buildNodeFullPath(node, idToNodeMap, parentIdGetter, nameGetter, rootParentId, delimiter),
                idGetter);
    }

    private static class DefaultChildrenSetter<T> implements ChildrenSetter<T> {
        @Override
        @SuppressWarnings("unchecked")
        public void setChildren(T parent, T child) {
            try {
                List<T> children = (List<T>) parent.getClass()
                        .getMethod("getChildren")
                        .invoke(parent);
                if (Objects.isNull(children)) {
                    children = new ArrayList<>();
                    parent.getClass()
                            .getMethod("setChildren", List.class)
                            .invoke(parent, children);
                }
                children.add(child);
            } catch (Exception e) {
                throw new RuntimeException("Failed to set children for parent node", e);
            }
        }
    }

    private static <T> String buildNodeFullPath(
            T node,
            Map<String, T> idToNodeMap,
            Function<T, String> parentIdGetter,
            Function<T, String> nameGetter,
            String rootParentId,
            String delimiter) {
        if (node == null) {
            return "";
        }
        String parentId = parentIdGetter.apply(node);
        if (Objects.equals(parentId, rootParentId)) {
            return nameGetter.apply(node);
        }
        T parent = idToNodeMap.get(parentId);
        String parentPath = buildNodeFullPath(parent, idToNodeMap, parentIdGetter, nameGetter, rootParentId, delimiter);
        String currentName = nameGetter.apply(node);
        return StringUtils.isBlank(parentPath) ? currentName : parentPath + delimiter + currentName;
    }
}

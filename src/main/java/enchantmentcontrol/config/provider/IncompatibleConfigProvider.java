package enchantmentcontrol.config.provider;

import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.util.DefaultIncompatibleGroups;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public class IncompatibleConfigProvider {
    private static volatile Map<Enchantment, Set<Enchantment>> incompatibleEnchantments = Collections.emptyMap();

    public static void reload() {
        List<Set<Enchantment>> groups = new ArrayList<>();
        for (List<String> group : ECConfig.readStringListTable(ECConfig.INCOMPAT_GROUPS.get()).values()) {
            Set<Enchantment> enchs = new HashSet<>();
            for (String id : group) {
                Enchantment ench = ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.tryParse(id));
                if (ench != null && id.equals(String.valueOf(ForgeRegistries.ENCHANTMENTS.getKey(ench)))) enchs.add(ench);
            }
            groups.add(enchs);
        }

        Map<Enchantment, Set<Enchantment>> map = new IdentityHashMap<>();
        for (Set<Enchantment> group : groups)
            for (Enchantment ench : group)
                for (Enchantment other : group)
                    if (ench != other) map.computeIfAbsent(ench, k -> new HashSet<>()).add(other);
        incompatibleEnchantments = map;
    }

    public static boolean areCompatible(Enchantment ench, Enchantment other) {
        Set<Enchantment> incompats = incompatibleEnchantments.get(ench);
        return incompats == null || !incompats.contains(other);
    }

    /** Writes the incompatibilities enchantments have on their own as groups into the config */
    public static void printDefaultIncompatibilities() {
        List<Enchantment> enchs = new ArrayList<>();
        ForgeRegistries.ENCHANTMENTS.forEach(enchs::add);
        int n = enchs.size();
        boolean[][] incompat = new boolean[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                incompat[i][j] = !enchs.get(i).isCompatibleWith(enchs.get(j));

        List<Set<Integer>> groups = findMaximalIncompatibilityGroups(incompat);
        groups.sort(Comparator.comparingInt(Set::size));

        Map<String, List<String>> out = new LinkedHashMap<>();
        int counter = 1;
        for (Set<Integer> group : groups) {
            if (group.size() <= 1) continue;
            List<String> ids = new ArrayList<>();
            for (int i : group) ids.add(String.valueOf(ForgeRegistries.ENCHANTMENTS.getKey(enchs.get(i))));
            Collections.sort(ids);
            String name = DefaultIncompatibleGroups.getName(ids);
            out.put(name != null ? name : "Group " + counter++, ids);
        }
        ECConfig.INCOMPAT_GROUPS.set(ECConfig.writeStringListTable(out));
    }

    /** Bron-Kerbosch: all maximal cliques of the incompatibility graph */
    private static List<Set<Integer>> findMaximalIncompatibilityGroups(boolean[][] incompat) {
        int n = incompat.length;
        Map<Integer, Set<Integer>> graph = new HashMap<>();
        for (int i = 0; i < n; i++) {
            Set<Integer> neighbors = new HashSet<>();
            for (int j = 0; j < n; j++) if (i != j && incompat[i][j]) neighbors.add(j);
            graph.put(i, neighbors);
        }
        List<Set<Integer>> results = new ArrayList<>();
        bronKerbosch(new HashSet<>(), new HashSet<>(graph.keySet()), new HashSet<>(), graph, results);
        return results;
    }

    private static void bronKerbosch(Set<Integer> r, Set<Integer> p, Set<Integer> x, Map<Integer, Set<Integer>> graph, List<Set<Integer>> results) {
        if (p.isEmpty() && x.isEmpty()) {
            results.add(new HashSet<>(r));
            return;
        }
        for (Integer v : new ArrayList<>(p)) {
            Set<Integer> neighbors = graph.get(v);
            Set<Integer> newR = new HashSet<>(r);
            newR.add(v);
            Set<Integer> newP = new HashSet<>(p);
            newP.retainAll(neighbors);
            Set<Integer> newX = new HashSet<>(x);
            newX.retainAll(neighbors);
            bronKerbosch(newR, newP, newX, graph, results);
            p.remove(v);
            x.add(v);
        }
    }
}

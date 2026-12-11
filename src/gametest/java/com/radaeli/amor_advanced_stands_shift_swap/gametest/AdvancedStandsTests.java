package com.radaeli.amor_advanced_stands_shift_swap.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static com.radaeli.amor_advanced_stands_shift_swap.gametest.TestSupport.*;

/**
 * End-to-end tests against the real Advanced Stands jar. The stand is driven only through its public right-click
 * behaviour, and the swap is triggered through the real interaction path ({@code ServerPlayerGameMode#useItemOn}),
 * which fires {@code PlayerInteractEvent.RightClickBlock}.
 */
@PrefixGameTestTemplate(false)
public final class AdvancedStandsTests {
    private static final String NS = ShiftSwapGameTestMod.MOD_ID;
    private static final String TEMPLATE = "empty";
    /** Height, above the armor stand's base, where a click reaches its boots. */
    private static final double BOOTS_HEIGHT = 0.05;
    private static final UUID PROXY_ID = UUID.fromString("6c0b8f5e-3a2d-4e7b-9a51-5d3f0c6a2b17");

    // ---------------------------------------------------------------- armor stand

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void armorFullSetSwapsWithFullSet(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_iron");
        fill(helper, stand, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
        ServerPlayer player = player(helper, "full");
        wear(player, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);

        check(shiftClick(helper, player, stand).consumesAction(), "the shift click was not handled");

        assertWearing(player, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
        assertInventoryEmpty(player);
        assertStandHolds(helper, stand, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
        assertProxyEmpty(helper);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void armorMovesIntoEmptyStand(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_wood");
        ServerPlayer player = player(helper, "toEmpty");
        wear(player, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);

        shiftClick(helper, player, stand);

        assertWearing(player, Items.AIR, Items.AIR, Items.AIR, Items.AIR);
        assertInventoryEmpty(player);
        assertStandHolds(helper, stand, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void armorMovesFromStandToBarePlayer(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_netherite");
        fill(helper, stand, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
        ServerPlayer player = player(helper, "fromStand");

        shiftClick(helper, player, stand);

        assertWearing(player, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
        assertInventoryEmpty(player);
        assertStandHolds(helper, stand);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void armorPartialSwap(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_gold");
        fill(helper, stand, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_BOOTS);
        ServerPlayer player = player(helper, "partial");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);

        shiftClick(helper, player, stand);

        assertWearing(player, Items.AIR, Items.DIAMOND_CHESTPLATE, Items.AIR, Items.DIAMOND_BOOTS);
        assertInventoryEmpty(player);
        assertStandHolds(helper, stand, Items.IRON_HELMET);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void armorItemsTheStandRejectsStayEquipped(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_diamond");
        fill(helper, stand, Items.IRON_HELMET, Items.IRON_CHESTPLATE);
        ServerPlayer player = player(helper, "rejected");
        wear(player, Items.CARVED_PUMPKIN, Items.ELYTRA, Items.AIR, Items.AIR);
        // Holding an item makes vanilla skip the stand's own click, so only our swap can move anything.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));

        shiftClick(helper, player, stand);

        // Pumpkin and elytra cannot go on the stand, so they stay; what the stand held goes to the inventory.
        assertWearing(player, Items.CARVED_PUMPKIN, Items.ELYTRA, Items.AIR, Items.AIR);
        assertInventoryHolds(player, Items.STICK, Items.IRON_HELMET, Items.IRON_CHESTPLATE);
        assertStandHolds(helper, stand);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void armorStandFacingEastSwaps(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_gold", Direction.EAST);
        check(facing(helper, stand) == Direction.EAST,
                "the stand does not face east: " + helper.getLevel().getBlockState(stand));
        fill(helper, stand, Items.DIAMOND_HELMET, Items.DIAMOND_BOOTS);
        ServerPlayer player = player(helper, "east");
        wear(player, Items.AIR, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.AIR);

        shiftClick(helper, player, stand);

        assertWearing(player, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.DIAMOND_BOOTS);
        assertStandHolds(helper, stand, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void armorUpperHalfClickSwaps(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_copper");
        fill(helper, stand, Items.CHAINMAIL_HELMET);
        ServerPlayer player = player(helper, "upper");
        wear(player, Items.AIR, Items.AIR, Items.AIR, Items.LEATHER_BOOTS);

        shiftClick(helper, player, stand.above());

        assertWearing(player, Items.CHAINMAIL_HELMET, Items.AIR, Items.AIR, Items.AIR);
        assertStandHolds(helper, stand, Items.LEATHER_BOOTS);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void fullInventoryDropsInsteadOfLosingItems(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_wood");
        fill(helper, stand, Items.IRON_HELMET);
        ServerPlayer player = player(helper, "full_inv");
        wear(player, Items.CARVED_PUMPKIN, Items.AIR, Items.AIR, Items.AIR); // helmet slot stays busy
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.items.size(); i++) {
            inventory.items.set(i, new ItemStack(Items.COBBLESTONE, 64));
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK, 64));

        shiftClick(helper, player, stand);

        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(4));
        check(drops.stream().anyMatch(e -> e.getItem().is(Items.IRON_HELMET)), "the helmet that did not fit was not dropped");
        assertStandHolds(helper, stand);
        drops.forEach(ItemEntity::discard);
        helper.succeed();
    }

    // ---------------------------------------------------------------- tool and weapon stands

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void toolStandSwapsWithHand(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "tool_stand_iron");
        fill(helper, stand, Items.DIAMOND_AXE);
        ServerPlayer player = player(helper, "tool");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));

        shiftClick(helper, player, stand);

        check(player.getMainHandItem().is(Items.DIAMOND_AXE), "main hand holds " + player.getMainHandItem());
        assertInventoryHolds(player, Items.DIAMOND_AXE);
        assertStandHolds(helper, stand, Items.IRON_PICKAXE);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void weaponStandSwapsWithHand(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "weapon_stand_gold");
        fill(helper, stand, Items.DIAMOND_SWORD);
        ServerPlayer player = player(helper, "weapon");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));

        shiftClick(helper, player, stand);

        check(player.getMainHandItem().is(Items.DIAMOND_SWORD), "main hand holds " + player.getMainHandItem());
        assertStandHolds(helper, stand, Items.IRON_SWORD);
        assertProxyEmpty(helper);
        helper.succeed();
    }

    // ---------------------------------------------------------------- when nothing must happen

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void plainClickKeepsOriginalBehaviour(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "armor_stand_wood");
        fill(helper, stand, Items.DIAMOND_BOOTS);
        ServerPlayer player = player(helper, "plain");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);

        player.setShiftKeyDown(false);
        player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                frontHit(stand, BOOTS_HEIGHT));

        // The stand's own empty-hand click hands its contents over; our swap does not run, so the helmet stays.
        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        check(player.getMainHandItem().is(Items.DIAMOND_BOOTS), "the original click did not run: " + player.getMainHandItem());
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void otherBlocksAreIgnored(GameTestHelper helper) {
        helper.setBlock(STAND, Blocks.CRAFTING_TABLE);
        ServerPlayer player = player(helper, "other");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);

        shiftClick(helper, player, helper.absolutePos(STAND));

        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        helper.succeed();
    }

    @GameTest(templateNamespace = NS, template = TEMPLATE)
    public static void sneakPlacingBlocksStillWorks(GameTestHelper helper) {
        BlockPos stand = placeStand(helper, "weapon_stand_wood");
        ServerPlayer player = player(helper, "placing");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_PLANKS, 4));

        player.setShiftKeyDown(true);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(stand).add(0, 0.5, 0), Direction.UP, stand, false);
        player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, top);

        helper.assertBlockPresent(Blocks.OAK_PLANKS, STAND.above());
        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        helper.succeed();
    }

    // ---------------------------------------------------------------- helpers

    private static Block stand(String path) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("advancedstands", path));
    }

    /** Places the stand like a player would (so the armor stand gets both halves) and returns its absolute position. */
    private static BlockPos placeStand(GameTestHelper helper, String path) {
        return placeStand(helper, path, Direction.NORTH);
    }

    /** Places the stand as a player standing two blocks to the {@code side} would, so it faces that side. */
    private static BlockPos placeStand(GameTestHelper helper, String path, Direction side) {
        helper.setBlock(STAND.below(), Blocks.STONE);
        helper.setBlock(STAND.south(), Blocks.STONE); // the tool stand hangs on a wall
        BlockPos pos = helper.absolutePos(STAND);
        FakePlayer placer = fake(helper, "placer");
        placer.moveTo(Vec3.atCenterOf(pos.relative(side, 2)));
        placer.setYRot(side.getOpposite().toYRot());
        placer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(stand(path)));
        BlockHitResult hit = path.startsWith("tool")
                ? new BlockHitResult(Vec3.atCenterOf(pos.south()).add(0, 0, -0.5), Direction.NORTH, pos.south(), false)
                : new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0, 0.5, 0), Direction.UP, pos.below(), false);
        placer.gameMode.useItemOn(placer, helper.getLevel(), placer.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        check(helper.getLevel().getBlockState(pos).is(stand(path)), "could not place " + path);
        placer.getInventory().clearContent();
        return pos;
    }

    /** Puts items on the stand through its own right-click. */
    private static void fill(GameTestHelper helper, BlockPos stand, Item... items) {
        FakePlayer filler = fake(helper, "filler");
        for (Item item : items) {
            filler.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            helper.getLevel().getBlockState(stand).useWithoutItem(helper.getLevel(), filler, hit(stand));
            check(filler.getMainHandItem().isEmpty(), "the stand refused " + item);
        }
    }

    /** Empties the stand through its own right-click and checks what came out. Destructive, use it last. */
    private static void assertStandHolds(GameTestHelper helper, BlockPos stand, Item... expected) {
        FakePlayer reader = fake(helper, "reader");
        reader.getInventory().clearContent();
        List<Item> found = new ArrayList<>();
        for (int round = 0; round < 8; round++) {
            int before = found.size();
            for (BlockHitResult spot : readSpots(helper, stand)) {
                reader.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                helper.getLevel().getBlockState(spot.getBlockPos()).useWithoutItem(helper.getLevel(), reader, spot);
                for (int s = 0; s < reader.getInventory().getContainerSize(); s++) {
                    ItemStack stack = reader.getInventory().removeItemNoUpdate(s);
                    if (!stack.isEmpty()) {
                        found.add(stack.getItem());
                    }
                }
            }
            if (found.size() == before) {
                break;
            }
        }
        check(sorted(found).equals(sorted(Arrays.asList(expected))), "stand holds " + found + ", expected " + Arrays.toString(expected));
    }

    /** The swap's proxy player must never keep an item. */
    private static void assertProxyEmpty(GameTestHelper helper) {
        FakePlayer proxy = FakePlayerFactory.get(helper.getLevel(), new GameProfile(PROXY_ID, "[AmorShiftSwap]"));
        check(proxy.getInventory().isEmpty(), "the proxy kept items");
    }

    private static InteractionResult shiftClick(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        player.setShiftKeyDown(true);
        try {
            return use(helper, player, pos);
        } finally {
            player.setShiftKeyDown(false);
        }
    }

    /** The real server interaction path, which fires PlayerInteractEvent.RightClickBlock. */
    private static InteractionResult use(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        return player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit(pos));
    }

    /**
     * Where a player clicks to take items out. The armor stand gives back the piece at the clicked height (since
     * Advanced Stands 2.0.0), so it is read on its front, which faces the test player (north), at each piece's height.
     */
    private static List<BlockHitResult> readSpots(GameTestHelper helper, BlockPos stand) {
        if (!BuiltInRegistries.BLOCK.getKey(helper.getLevel().getBlockState(stand).getBlock()).getPath().startsWith("armor")) {
            return List.of(hit(stand));
        }
        List<BlockHitResult> spots = new ArrayList<>();
        Direction front = facing(helper, stand);
        for (double height : new double[]{BOOTS_HEIGHT, 0.5, 0.95, 1.5}) {
            spots.add(frontHit(stand, height, front));
        }
        return spots;
    }

    /** The stand's {@code facing} property, read by name only. */
    private static Direction facing(GameTestHelper helper, BlockPos stand) {
        BlockState state = helper.getLevel().getBlockState(stand);
        for (Property<?> property : state.getProperties()) {
            if ("facing".equals(property.getName()) && state.getValue(property) instanceof Direction direction) {
                return direction;
            }
        }
        throw new GameTestAssertException("the stand has no facing property: " + state);
    }

    private static BlockHitResult frontHit(BlockPos stand, double height) {
        return frontHit(stand, height, Direction.NORTH);
    }

    private static BlockHitResult frontHit(BlockPos stand, double height, Direction front) {
        Vec3 location = Vec3.atBottomCenterOf(stand).add(front.getStepX() * 0.5, height, front.getStepZ() * 0.5);
        return new BlockHitResult(location, front, height < 1 ? stand : stand.above(), false);
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
    }

}

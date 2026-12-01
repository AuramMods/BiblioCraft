package art.arcane.bibliocraft.client;

import art.arcane.bibliocraft.BiblioCraft;
import art.arcane.bibliocraft.block.SeatBlock;
import art.arcane.bibliocraft.block.TableBlock;
import art.arcane.bibliocraft.config.BiblioConfig;
import art.arcane.bibliocraft.blockentity.BookcaseBlockEntity;
import art.arcane.bibliocraft.blockentity.ClipboardBlockEntity;
import art.arcane.bibliocraft.blockentity.CookieJarBlockEntity;
import art.arcane.bibliocraft.blockentity.DeskBlockEntity;
import art.arcane.bibliocraft.blockentity.FancyWorkbenchBlockEntity;
import art.arcane.bibliocraft.blockentity.PrintingPressBlockEntity;
import art.arcane.bibliocraft.blockentity.PaintingPressBlockEntity;
import art.arcane.bibliocraft.blockentity.SeatBlockEntity;
import art.arcane.bibliocraft.blockentity.TableBlockEntity;
import art.arcane.bibliocraft.blockentity.TypesettingTableBlockEntity;
import art.arcane.bibliocraft.item.ColoredBlockItem;
import art.arcane.bibliocraft.item.ReadingGlassesItem;
import art.arcane.bibliocraft.registry.ModBlockEntities;
import art.arcane.bibliocraft.registry.ModBlocks;
import art.arcane.bibliocraft.registry.ModEntities;
import art.arcane.bibliocraft.registry.ModItems;
import art.arcane.bibliocraft.registry.ModMenus;
import art.arcane.bibliocraft.registry.ModParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;

@Mod.EventBusSubscriber(modid = BiblioCraft.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.SEAT_ENTITY.get(), NoopRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SHELF.get(), configurable(ShelfRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.FURNITURE_PANELER.get(), configurable(FurniturePanelerRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.POTION_SHELF.get(), configurable(RackRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.TOOL_RACK.get(), configurable(RackRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.CASE.get(), configurable(DisplayCaseRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.DINNER_PLATE.get(), configurable(DinnerPlateRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.DISC_RACK.get(), configurable(DiscRackRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.SWORD_PEDESTAL.get(), configurable(SwordPedestalRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.TYPEWRITER.get(), configurable(TypewriterRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.DESK.get(), configurable(DeskRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.CLIPBOARD.get(), configurable(ClipboardRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.ARMOR_STAND.get(), configurable(ArmorStandRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.TABLE.get(), configurable(TableRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.LABEL.get(), configurable(SignDisplayRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.FANCY_SIGN.get(), configurable(SignDisplayRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.CLOCK.get(), configurable(ClockRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.FRAMED_CHEST.get(), configurable(FramedChestRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.PRINTING_PRESS.get(), configurable(PrintingPressRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.PAINTING_PRESS.get(), configurable(PaintingPressRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.PAINTING_FRAME_BORDERLESS.get(), configurable(PaintingFrameRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.PAINTING_FRAME_FLAT.get(), configurable(PaintingFrameRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.PAINTING_FRAME_SIMPLE.get(), configurable(PaintingFrameRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.PAINTING_FRAME_MIDDLE.get(), configurable(PaintingFrameRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.PAINTING_FRAME_FANCY.get(), configurable(PaintingFrameRenderer::new));
        event.registerBlockEntityRenderer(ModBlockEntities.MAP_FRAME.get(), configurable(MapFrameRenderer::new));
    }

    private static <T extends BlockEntity> BlockEntityRendererProvider<T> configurable(BlockEntityRendererProvider<T> provider) {
        return context -> new ConfigurableRenderer<>(provider.create(context));
    }

    private record ConfigurableRenderer<T extends BlockEntity>(BlockEntityRenderer<T> delegate)
            implements BlockEntityRenderer<T> {
        @Override
        public void render(T entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (!BiblioConfig.COMMON.disablerenderers.get()) {
                delegate.render(entity, partialTick, pose, buffers, light, overlay);
            }
        }

        @Override
        public boolean shouldRenderOffScreen(T entity) {
            return delegate.shouldRenderOffScreen(entity);
        }

        @Override
        public int getViewDistance() {
            return delegate.getViewDistance();
        }

        @Override
        public boolean shouldRender(T entity, Vec3 camera) {
            return delegate.shouldRender(entity, camera);
        }
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        TypewriterRenderer.registerModels(event);
        ClockRenderer.registerModels(event);
        FramedChestRenderer.registerModels(event);
        PrintingPressRenderer.registerModels(event);
        event.register(PaintingPressRenderer.LID);
        event.register(MapFrameRenderer.PIN);
        AtlasHandRenderer.registerModels(event);
    }

    @SubscribeEvent
    public static void paintingResources(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new ClientPaintingArt());
    }

    @SubscribeEvent
    public static void registerModelLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register("waypoint_compass", (IGeometryLoader<WaypointCompassModel>) WaypointCompassModel::read);
        event.register("atlas", (IGeometryLoader<AtlasModel>) AtlasModel::read);
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.CATALOG.get(), CatalogParticle.Provider::new);
    }

    @SubscribeEvent
    public static void setupClient(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.SHELF.get(), ShelfScreen::new);
            MenuScreens.register(ModMenus.BOOKCASE.get(), BookcaseScreen::new);
            MenuScreens.register(ModMenus.POTION_SHELF.get(), RackScreen::new);
            MenuScreens.register(ModMenus.TOOL_RACK.get(), RackScreen::new);
            MenuScreens.register(ModMenus.CASE.get(), DisplayCaseScreen::new);
            MenuScreens.register(ModMenus.COOKIE_JAR.get(), CookieJarScreen::new);
            MenuScreens.register(ModMenus.DINNER_PLATE.get(), DinnerPlateScreen::new);
            MenuScreens.register(ModMenus.DISC_RACK.get(), DiscRackScreen::new);
            MenuScreens.register(ModMenus.DESK.get(), DeskScreen::new);
            MenuScreens.register(ModMenus.DESK_BOOK.get(), DeskBookScreen::new);
            MenuScreens.register(ModMenus.CLIPBOARD.get(), ClipboardScreen::new);
            MenuScreens.register(ModMenus.SLOTTED_BOOK.get(), SlottedBookScreen::new);
            MenuScreens.register(ModMenus.TESTER.get(), ItemTesterScreen::new);
            MenuScreens.register(ModMenus.REDSTONE_BOOK.get(), RedstoneBookScreen::new);
            MenuScreens.register(ModMenus.BIG_BOOK.get(), BigBookScreen::new);
            MenuScreens.register(ModMenus.ARMOR_STAND.get(), ArmorStandScreen::new);
            MenuScreens.register(ModMenus.TABLE.get(), TableScreen::new);
            MenuScreens.register(ModMenus.LABEL.get(), LabelScreen::new);
            MenuScreens.register(ModMenus.FANCY_SIGN.get(), FancySignScreen::new);
            MenuScreens.register(ModMenus.CLOCK.get(), ClockScreen::new);
            MenuScreens.register(ModMenus.STOCKROOM_CATALOG.get(), StockroomCatalogScreen::new);
            MenuScreens.register(ModMenus.WAYPOINT_COMPASS.get(), WaypointCompassScreen::new);
            MenuScreens.register(ModMenus.FRAMED_CHEST.get(), FramedChestScreen::new);
            MenuScreens.register(ModMenus.FANCY_WORKBENCH.get(), FancyWorkbenchScreen::new);
            MenuScreens.register(ModMenus.RECIPE_BOOK.get(), RecipeBookScreen::new);
            MenuScreens.register(ModMenus.FURNITURE_PANELER.get(), FurniturePanelerScreen::new);
            MenuScreens.register(ModMenus.TYPESETTING_TABLE.get(), TypesettingTableScreen::new);
            MenuScreens.register(ModMenus.PRINTING_PRESS.get(), PrintingPressScreen::new);
            MenuScreens.register(ModMenus.PAINTING_PRESS.get(), PaintingPressScreen::new);
            MenuScreens.register(ModMenus.PAINTING.get(), PaintingFrameScreen::new);
            MenuScreens.register(ModMenus.MAP_FRAME.get(), MapFrameScreen::new);
            MenuScreens.register(ModMenus.ATLAS.get(), AtlasScreen::new);
            ItemProperties.register(ModItems.BIBLIO_GLASSES.get(),
                    ResourceLocation.fromNamespaceAndPath(BiblioCraft.MODID, "glasses_variant"),
                    (stack, level, entity, seed) -> ReadingGlassesItem.variant(stack).id());
            var colorProperty = ResourceLocation.fromNamespaceAndPath(BiblioCraft.MODID, "furniture_color");
            ModBlocks.getTabItems().forEach(entry -> {
                if (entry.get() instanceof ColoredBlockItem colored) {
                    ItemProperties.register(colored, colorProperty,
                            (stack, level, entity, seed) -> ColoredBlockItem.getColor(stack).getId());
                }
            });
        });
    }

    @SubscribeEvent
    public static void wrapFurnitureModels(ModelEvent.ModifyBakingResult event) {
        var furniture = List.of(ModBlocks.SHELF, ModBlocks.FURNITURE_PANELER, ModBlocks.BOOKCASE,
                ModBlocks.BOOKCASE_CREATIVE, ModBlocks.TOOL_RACK, ModBlocks.POTION_SHELF,
                ModBlocks.CASE, ModBlocks.DESK, ModBlocks.ARMOR_STAND, ModBlocks.TABLE, ModBlocks.LABEL,
                ModBlocks.FANCY_SIGN, ModBlocks.CLOCK, ModBlocks.FRAMED_CHEST, ModBlocks.FANCY_WORKBENCH);
        var furniturePaths = new LinkedHashSet<String>();
        var targets = new LinkedHashSet<ModelResourceLocation>();
        for (var block : furniture) {
            furniturePaths.add(block.getId().getPath());
            targets.add(new ModelResourceLocation(block.getId(), "inventory"));
            for (var state : block.get().getStateDefinition().getPossibleStates()) {
                targets.add(BlockModelShaper.stateToModelLocation(state));
            }
        }
        for (var block : List.of(ModBlocks.MAP_FRAME, ModBlocks.PAINTING_FRAME_BORDERLESS, ModBlocks.PAINTING_FRAME_FANCY,
                ModBlocks.PAINTING_FRAME_FLAT, ModBlocks.PAINTING_FRAME_MIDDLE, ModBlocks.PAINTING_FRAME_SIMPLE,
                ModBlocks.SEAT, ModBlocks.CLIPBOARD, ModBlocks.COOKIE_JAR, ModBlocks.TYPESETTING_TABLE,
                ModBlocks.PRINTING_PRESS, ModBlocks.PAINTING_PRESS)) {
            if (block == ModBlocks.MAP_FRAME || block == ModBlocks.SEAT || block.getId().getPath().startsWith("painting_frame_")) {
                targets.add(new ModelResourceLocation(block.getId(), "inventory"));
            }
            for (var state : block.get().getStateDefinition().getPossibleStates()) {
                targets.add(BlockModelShaper.stateToModelLocation(state));
            }
        }
        var bookcases = Set.of(ModBlocks.BOOKCASE.getId().getPath(), ModBlocks.BOOKCASE_CREATIVE.getId().getPath());
        var seatbacks = new LinkedHashSet<String>();
        for (var item : List.of(ModItems.SEAT_BACK_1, ModItems.SEAT_BACK_2, ModItems.SEAT_BACK_3,
                ModItems.SEAT_BACK_4, ModItems.SEAT_BACK_5)) {
            seatbacks.add(item.getId().getPath());
            targets.add(new ModelResourceLocation(item.getId(), "inventory"));
        }
        targets.add(new ModelResourceLocation(ModItems.PAINTING_CANVAS.getId(), "inventory"));
        var books = ResourceLocation.fromNamespaceAndPath(BiblioCraft.MODID, "block/bookcase_books");
        var cookies = ResourceLocation.withDefaultNamespace("item/cookie");
        var deskBooks = ResourceLocation.fromNamespaceAndPath(BiblioCraft.MODID, "block/desk_books");
        var deskCarpet = ResourceLocation.withDefaultNamespace("block/white_wool");
        var typesetting = ResourceLocation.fromNamespaceAndPath(BiblioCraft.MODID, "block/typesettingtable");
        BiFunction<ModelResourceLocation, BakedModel, BakedModel> wrap = (location, model) -> {
            String path = location.getPath();
            if (path.equals(ModBlocks.MAP_FRAME.getId().getPath())) {
                return "inventory".equals(location.getVariant()) ? new FurnitureMaterialModel(model)
                        : new MapFrameModel(model);
            }
            if (path.startsWith("painting_frame_")) {
                return "inventory".equals(location.getVariant()) ? new FurnitureMaterialModel(model)
                        : new PaintingFrameModel(model);
            }
            if (path.equals(ModItems.PAINTING_CANVAS.getId().getPath()) && "inventory".equals(location.getVariant())) {
                return new PaintingCanvasModel(model);
            }
            if (path.equals(ModBlocks.DESK.getId().getPath()) && !"inventory".equals(location.getVariant())) {
                model = new SlotVisibilityModel(model, deskBooks, DeskBlockEntity.VISIBLE_PARTS);
                model = new SlotVisibilityModel(model, deskCarpet, DeskBlockEntity.VISIBLE_PARTS);
            }
            if (path.equals(ModBlocks.TABLE.getId().getPath()) && !"inventory".equals(location.getVariant())) {
                model = new SlotVisibilityModel(model, (state, data) -> TableBlock.visibleParts(state,
                        data.has(TableBlockEntity.CLOTH_COLOR), data.has(TableBlockEntity.CARPET_COLOR)));
            }
            if (path.equals(ModBlocks.SEAT.getId().getPath())) {
                if (!"inventory".equals(location.getVariant())) {
                    model = new SlotVisibilityModel(model, (state, data) -> {
                        var appearance = data.get(SeatBlockEntity.APPEARANCE);
                        return SeatBlock.visibleParts(state, appearance == null ? 0 : appearance.back(),
                                appearance != null && appearance.carpet() != null);
                    });
                }
                return new FurnitureMaterialModel(model, true);
            }
            if (seatbacks.contains(path) && "inventory".equals(location.getVariant())) {
                return new FurnitureMaterialModel(model, true);
            }
            if (furniturePaths.contains(path)) {
                model = new FurnitureMaterialModel(model);
            }
            if ("inventory".equals(location.getVariant())) {
                return model;
            }
            if (path.equals(ModBlocks.CLIPBOARD.getId().getPath())) {
                return new SlotVisibilityModel(model, null, ClipboardBlockEntity.VISIBLE_PARTS);
            }
            if (path.equals(ModBlocks.FANCY_WORKBENCH.getId().getPath())) {
                return new SlotVisibilityModel(model, books, FancyWorkbenchBlockEntity.OCCUPIED_BOOKS);
            }
            if (bookcases.contains(path)) {
                return new SlotVisibilityModel(model, books, BookcaseBlockEntity.OCCUPIED_SLOTS);
            }
            if (path.equals(ModBlocks.COOKIE_JAR.getId().getPath())) {
                return new SlotVisibilityModel(model, cookies, CookieJarBlockEntity.VISIBLE_COOKIES);
            }
            if (path.equals(ModBlocks.TYPESETTING_TABLE.getId().getPath())) {
                return new SlotVisibilityModel(model, typesetting, TypesettingTableBlockEntity.VISIBLE_PARTS);
            }
            if (path.equals(ModBlocks.PRINTING_PRESS.getId().getPath())) {
                return new PrintingPressModel(model);
            }
            if (path.equals(ModBlocks.PAINTING_PRESS.getId().getPath())) {
                return new SlotVisibilityModel(model, null, PaintingPressBlockEntity.VISIBLE_PARTS);
            }
            return model;
        };
        var models = event.getModels();
        for (var id : targets) {
            var model = models.get(id);
            if (model != null) models.put(id, wrap.apply(id, model));
        }
        for (var id : FramedChestRenderer.lidModels()) {
            var model = models.get(id);
            if (model != null) models.put(id, new FurnitureMaterialModel(model));
        }
        var grandfatherCase = models.get(ClockRenderer.GRANDFATHER_CASE);
        if (grandfatherCase != null) {
            models.put(ClockRenderer.GRANDFATHER_CASE, new FurnitureMaterialModel(grandfatherCase));
        }
    }
}

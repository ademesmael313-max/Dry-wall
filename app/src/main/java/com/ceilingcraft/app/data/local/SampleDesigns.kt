package com.ceilingcraft.app.data.local

import com.ceilingcraft.app.domain.model.BuildStep
import com.ceilingcraft.app.domain.model.CeilingDesign
import com.ceilingcraft.app.domain.model.CeilingStyle
import com.ceilingcraft.app.domain.model.Difficulty
import com.ceilingcraft.app.domain.model.RoomCategory

/**
 * Eight clearly labeled sample drywall ceiling designs for offline-first browsing.
 * Image URLs use placeholders with built-in architectural Canvas fallback when offline.
 * Video URL points to a clearly labeled public sample MP4 stream for player testing.
 */
object SampleDesigns {

    private const val SAMPLE_VIDEO_URL =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"

    val all: List<CeilingDesign> = listOf(
        CeilingDesign(
            id = "design-01",
            code = "CC-101",
            title = "Warm Amber LED Cove Tray",
            description = "A clean single-step recessed tray ceiling with concealed warm 3000K LED strip channels around the perimeter. Ideal for creating soft ambient depth in modern living rooms.",
            room = RoomCategory.LIVING_ROOM,
            style = CeilingStyle.LED_COVE,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedTime = "2 days",
            imageUrls = listOf(
                "https://placehold.co/1200x800/1C1B19/D4943A.png?text=LED+Cove+Tray+Placeholder+1",
                "https://placehold.co/1200x800/262421/FAF8F4.png?text=LED+Cove+Tray+Placeholder+2",
                "https://placehold.co/1200x800/D4943A/1C1B19.png?text=LED+Cove+Tray+Placeholder+3"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "12.5mm standard gypsum boards",
                "CD 60/27 main ceiling profiles",
                "UD 28/27 perimeter wall tracks",
                "Direct hangers & threaded rods",
                "Aluminum LED diffuser channels (3000K)",
                "Drywall screws (25mm & 35mm)",
                "Paper joint tape & joint compound"
            ),
            tools = listOf(
                "Laser level",
                "Chalk line",
                "Tin snips",
                "Drywall screw gun",
                "Utility knife",
                "Taping knives (150mm & 300mm)"
            ),
            steps = listOf(
                BuildStep(1, "Mark layout & cove drop", "Use a laser level to snap the main ceiling height and the 120mm lower perimeter cove drop."),
                BuildStep(2, "Install perimeter UD tracks", "Anchor UD 28/27 tracks around all walls using appropriate wall plugs every 500mm."),
                BuildStep(3, "Hang CD framing grid", "Suspend CD 60/27 profiles at 600mm centers and verify level across the room."),
                BuildStep(4, "Frame the LED lip", "Add a 60mm vertical fascia lip along the inner tray edge to conceal the LED strip."),
                BuildStep(5, "Board, tape & finish", "Fasten gypsum boards, tape all seams, apply three light coats of compound, and sand smooth.")
            ),
            safetyTips = listOf(
                "Wear safety goggles and a P2/N95 dust mask when cutting or sanding gypsum board.",
                "Use a stable scaffold or platform ladder—never overreach.",
                "Have a licensed electrician wire the LED driver and low-voltage transformer."
            ),
            isFeatured = true
        ),
        CeilingDesign(
            id = "design-02",
            code = "CC-102",
            title = "Architectural Coffered Grid",
            description = "Deep geometric drywall coffers that add timeless architectural rhythm and acoustic softness to formal living rooms, halls, or executive offices.",
            room = RoomCategory.HALL,
            style = CeilingStyle.COFFERED,
            difficulty = Difficulty.ADVANCED,
            estimatedTime = "3–4 days",
            imageUrls = listOf(
                "https://placehold.co/1200x800/FAF8F4/1C1B19.png?text=Coffered+Grid+Placeholder+1",
                "https://placehold.co/1200x800/EAE4DA/1C1B19.png?text=Coffered+Grid+Placeholder+2"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "12.5mm gypsum boards",
                "CD 60/27 & UD 28/27 metal profiles",
                "Corner beads (galvanized or paper-faced)",
                "Suspension hangers & anchors",
                "25mm drywall screws",
                "Joint compound & fiberglass mesh tape"
            ),
            tools = listOf(
                "Laser level",
                "Measuring tape & framing square",
                "Tin snips",
                "Screw gun",
                "Corner trowel",
                "Pole sander"
            ),
            steps = listOf(
                BuildStep(1, "Divide room into even bays", "Measure both room axes and lay out symmetrical coffer bays with 150–200mm wide beams."),
                BuildStep(2, "Build suspended box framing", "Assemble parallel and cross-beam CD frames hung independently from the structural slab."),
                BuildStep(3, "Clad beam soffits and sides", "Screw bottom strips first, then side strips for crisp, square edges."),
                BuildStep(4, "Install corner beads", "Set rigid corner beads on every external edge to protect beams from chipping."),
                BuildStep(5, "Feather, sand & prime", "Apply three coats of joint compound, sand flat, and seal with drywall primer.")
            ),
            safetyTips = listOf(
                "Support heavy cross-beam frames with two installers during anchoring.",
                "De-energize ceiling circuits before drilling into the structural slab."
            ),
            isFeatured = true
        ),
        CeilingDesign(
            id = "design-03",
            code = "CC-103",
            title = "Serene Floating Bedroom Tray",
            description = "A calm recessed center panel framed by a slim perimeter drop, giving bedrooms a soft hotel-suite feel while hiding curtain tracks cleanly.",
            room = RoomCategory.BEDROOM,
            style = CeilingStyle.TRAY,
            difficulty = Difficulty.BEGINNER,
            estimatedTime = "1.5 days",
            imageUrls = listOf(
                "https://placehold.co/1200x800/2E2B27/F4EFE7.png?text=Floating+Tray+Placeholder+1",
                "https://placehold.co/1200x800/F1ECE4/1C1B19.png?text=Floating+Tray+Placeholder+2"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "12.5mm gypsum boards",
                "UD 28/27 & CD 60/27 profiles",
                "Direct hangers",
                "Shadow-gap trim bead",
                "Drywall screws & joint compound"
            ),
            tools = listOf(
                "Laser level",
                "Drywall lifter (optional)",
                "Screw gun",
                "Utility knife",
                "Taping knife"
            ),
            steps = listOf(
                BuildStep(1, "Snap perimeter drop line", "Mark a 400mm wide perimeter band around the bedroom walls, leaving a curtain pocket by the window."),
                BuildStep(2, "Install framing & curtain recess", "Anchor UD tracks and drop the perimeter frame 100mm below the center panel."),
                BuildStep(3, "Hang boards & stagger joints", "Screw gypsum panels perpendicular to CD profiles, staggering end joints."),
                BuildStep(4, "Finish joints & shadow gap", "Tape seams and apply smooth compound coats up to the shadow-gap trim.")
            ),
            safetyTips = listOf(
                "Use a drywall panel lift or a helper when lifting full 1200×2500mm boards overhead."
            ),
            isFeatured = true
        ),
        CeilingDesign(
            id = "design-04",
            code = "CC-104",
            title = "Minimal Flush Kitchen Plane",
            description = "Moisture-resistant flat gypsum ceiling with crisp shadow-line perimeters and recessed downlight cutouts tailored for bright, easy-to-clean kitchens.",
            room = RoomCategory.KITCHEN,
            style = CeilingStyle.MINIMAL,
            difficulty = Difficulty.BEGINNER,
            estimatedTime = "1 day",
            imageUrls = listOf(
                "https://placehold.co/1200x800/F1ECE4/1C1B19.png?text=Minimal+Kitchen+Placeholder+1"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "12.5mm moisture-resistant (green) gypsum board",
                "Galvanized CD & UD profiles",
                "Corrosion-resistant drywall screws",
                "Moisture-resistant joint compound",
                "Shadow-gap L-trim"
            ),
            tools = listOf(
                "Hole saw kit (for downlights)",
                "Laser level",
                "Tin snips",
                "Screw gun",
                "Sanding block"
            ),
            steps = listOf(
                BuildStep(1, "Level perimeter height", "Snap a continuous datum line clearing hood ducting and wiring runs."),
                BuildStep(2, "Install grid framing", "Hang CD profiles at 400mm centers for extra rigidity in humid areas."),
                BuildStep(3, "Cut downlight openings", "Transfer fixture centers and cut clean circular holes before lifting boards."),
                BuildStep(4, "Board, seal & finish", "Fasten green boards and finish joints with moisture-resistant compound.")
            ),
            safetyTips = listOf(
                "Ensure exhaust hood ducting is sealed before closing the ceiling cavity.",
                "Always use moisture-resistant boards in cooking zones."
            )
        ),
        CeilingDesign(
            id = "design-05",
            code = "CC-105",
            title = "Sculpted Curved Wave Accent",
            description = "Flowing organic curves built with flexible 6.5mm gypsum board over curved stud tracks—a standout feature above dining areas or reception desks.",
            room = RoomCategory.COMMERCIAL,
            style = CeilingStyle.CURVED,
            difficulty = Difficulty.ADVANCED,
            estimatedTime = "3 days",
            imageUrls = listOf(
                "https://placehold.co/1200x800/D4943A/FFFFFF.png?text=Curved+Wave+Placeholder+1",
                "https://placehold.co/1200x800/1C1B19/E8B466.png?text=Curved+Wave+Placeholder+2"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "6.5mm flexible bending gypsum board",
                "Notched flexible UD tracks",
                "CD profiles & curved templates",
                "25mm fine-thread screws",
                "Flexible paper-faced corner bead",
                "Ready-mix joint compound"
            ),
            tools = listOf(
                "Jigsaw (for plywood curve templates)",
                "Tin snips",
                "Chalk line",
                "Screw gun",
                "Curved sanding sponge"
            ),
            steps = listOf(
                BuildStep(1, "Draw full-scale curve template", "Plot the wave radius on plywood or directly on the floor to keep curves smooth."),
                BuildStep(2, "Bend flexible perimeter tracks", "Snip UD flanges every 50mm so tracks bend smoothly along the template."),
                BuildStep(3, "Install closely spaced CD ribs", "Place cross-ribs every 300mm to prevent flat spots along the curve."),
                BuildStep(4, "Fasten flexible board in two layers", "Mist the board lightly if needed, bend gradually, and screw from one end to the other."),
                BuildStep(5, "Skim & sand with curve sponge", "Apply thin coats of compound following the curve arc until seamless.")
            ),
            safetyTips = listOf(
                "Wear cut-resistant gloves when handling snipped metal track flanges."
            )
        ),
        CeilingDesign(
            id = "design-06",
            code = "CC-106",
            title = "Executive Linear Light Office",
            description = "Sleek modern office ceiling integrating recessed aluminum linear LED channels across a crisp matte white gypsum plane for glare-free workspace lighting.",
            room = RoomCategory.OFFICE,
            style = CeilingStyle.MODERN,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedTime = "2 days",
            imageUrls = listOf(
                "https://placehold.co/1200x800/262421/E8B466.png?text=Linear+Office+Placeholder+1"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "12.5mm acoustic or standard gypsum boards",
                "Trimless plaster-in linear LED profiles",
                "CD 60/27 & UD 28/27 framing",
                "Acoustic mineral wool batts (optional)",
                "Joint tape & fine finishing compound"
            ),
            tools = listOf(
                "Laser level",
                "Track saw / utility knife",
                "Tin snips",
                "Screw gun",
                "Wide taping knife (300mm)"
            ),
            steps = listOf(
                BuildStep(1, "Coordinate lighting layout", "Align linear LED slots directly above desk zones and perpendicular to natural windows."),
                BuildStep(2, "Hang insulated framing", "Install CD grid at 600mm centers and lay acoustic wool batts above the frame."),
                BuildStep(3, "Mount plaster-in channels", "Fix aluminum LED channels flush with the future gypsum board face."),
                BuildStep(4, "Skim flush to diffuser lip", "Feather compound tightly to the channel flanges so light appears built into the ceiling.")
            ),
            safetyTips = listOf(
                "Wear long sleeves and eye protection when placing mineral wool insulation."
            )
        ),
        CeilingDesign(
            id = "design-07",
            code = "CC-107",
            title = "Classic Crown Moulding Salon",
            description = "Timeless flat plasterboard ceiling accented with layered perimeter mouldings and a central medallion frame, blending traditional proportion with drywall speed.",
            room = RoomCategory.LIVING_ROOM,
            style = CeilingStyle.CLASSIC,
            difficulty = Difficulty.INTERMEDIATE,
            estimatedTime = "2 days",
            imageUrls = listOf(
                "https://placehold.co/1200x800/FAF8F4/635D53.png?text=Classic+Crown+Placeholder+1"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "12.5mm gypsum boards",
                "CD/UD ceiling grid profiles",
                "Gypsum or polyurethane crown moulding",
                "Moulding adhesive & finishing compound",
                "Drywall screws & joint tape"
            ),
            tools = listOf(
                "Miter box or miter saw",
                "Laser level",
                "Caulking gun",
                "Screw gun",
                "Fine sanding block"
            ),
            steps = listOf(
                BuildStep(1, "Install flat gypsum ceiling", "Frame and board a perfectly flat base ceiling with taped and sanded seams."),
                BuildStep(2, "Cut mitered moulding corners", "Measure wall angles and cut tight 45-degree inside and outside corners."),
                BuildStep(3, "Adhere & pin mouldings", "Apply adhesive along contact edges and press firmly against the ceiling datum line."),
                BuildStep(4, "Caulk seams & paint matte", "Fill tiny hairlines with paintable acrylic caulk and roll two coats of flat ceiling paint.")
            ),
            safetyTips = listOf(
                "Work with a vacuum connected when cutting polyurethane or gypsum mouldings indoors."
            )
        ),
        CeilingDesign(
            id = "design-08",
            code = "CC-108",
            title = "Rhythmic Corridor Baffle Cove",
            description = "A sleek narrow-corridor ceiling using alternating recessed light slots to elongate the hallway and guide movement smoothly between rooms.",
            room = RoomCategory.CORRIDOR,
            style = CeilingStyle.MODERN,
            difficulty = Difficulty.BEGINNER,
            estimatedTime = "1 day",
            imageUrls = listOf(
                "https://placehold.co/1200x800/141311/D4943A.png?text=Corridor+Baffle+Placeholder+1"
            ),
            videoUrl = SAMPLE_VIDEO_URL,
            materials = listOf(
                "12.5mm gypsum boards",
                "UD 28/27 wall channels & CD profiles",
                "Recessed aluminum cove trims",
                "25mm drywall screws",
                "Joint tape & compound"
            ),
            tools = listOf(
                "Laser level",
                "Tin snips",
                "Drywall screw gun",
                "Utility knife",
                "Taping knife"
            ),
            steps = listOf(
                BuildStep(1, "Check corridor squareness", "Measure width at both ends so the light slots run parallel to the main sightline."),
                BuildStep(2, "Install perimeter tracks", "Anchor UD channels to both long corridor walls at the finished ceiling height."),
                BuildStep(3, "Place transverse CD profiles", "Because corridors are narrow, wall-to-wall CD profiles spaced 500mm apart often need minimal hangers."),
                BuildStep(4, "Cut slot openings & finish", "Board the ceiling, insert cove trims, tape seams, and sand smooth.")
            ),
            safetyTips = listOf(
                "Keep hallways clear of stacked boards and offcuts to prevent tripping hazards."
            )
        )
    )
}

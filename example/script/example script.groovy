/*
 * All names for screen/plate/run have to be unique => best option is to use the directory name,
 * which cannot be duplicated at the same level.
 * 
 */
#@File(label="Choose one screen experiment", style="directory") pathToScreenExperiment

// main screen map, containing the full hierarchy <screen <plate <run <well <image>>>>>
Map<String, Map<String, Map<String, Map<String, List<File>>>>> screenHierarchy = new HashMap<>();

// plate map, containing the hierarchy <plate <run <well <image>>>>
Map<String, Map<String, Map<String, List<File>>>> plateHierarchy = new HashMap<>();

// main screen map, containing the screen name and the path to the final companion.ome file
// screen name has to be unique.
Map<String, String> screenOutputFolder = new HashMap<>();


// define the regex to parse the files and get the well row and column
def pattern = /.*_(?<row>\w)(?<column>\d*).*/
def regex = Pattern.compile(pattern)


// looping over the multiple plates within the current screen
pathToScreenExperiment.listFiles().each{plateDir ->
							
	// run map, containing the hierarchy <run <well <image>>>
	Map<String, Map<String, List<File>>> plateAcquisitionHierarchy = new HashMap<>();

	// only read directory, not files
	if(plateDir.isDirectory()){
	
		// looping over the multiple runs within the current plate
		plateDir.listFiles().each{runDir ->
			
			// well map, containing the <well <image>>
			Map<String, List<File>> wellHierarchy = new HashMap<>();
			
			// only read directory, not files
			if(runDir.isDirectory()){
				
				// looping over the images within the current run
				runDir.listFiles().each{imageFile ->

					// only read files, excluding bfmemo which are generated along the way
					if(imageFile.isFile() && !imageFile.getName().endsWith(".bfmemo")){
						String imageName = imageFile.getName()
						
						// match the regex
						def matcher = regex.matcher(imageName)
						if(matcher.find()){
							// extract the wellID => unique per run
							String row = matcher.group("row")
							String column = matcher.group("column")
							String wellId = row+column
						
							List<File> wellImages = new ArrayList<>()
							if(wellHierarchy.containsKey(wellId)){
								wellImages = wellHierarchy.get(wellId)
							}
							
							// add image into the current well
							wellImages.add(imageFile)
							wellHierarchy.put(wellId, wellImages);
						}
					}
				}	
				// get run name
				String runName = runDir.getName()
				
				// add images/wells into the current run map
				plateAcquisitionHierarchy.put(runName, wellHierarchy)
				
			}
		}
		
		// get plate name
		String plateName = plateDir.getName()
		
		// add runs hierarchy into the current plate map
		plateHierarchy.put(plateName, plateAcquisitionHierarchy)
	}
}

// get screen name
String screenName = pathToScreenExperiment.getName()

// add plates hierarchy into the current screen map
screenHierarchy.put(screenName, plateHierarchy)

// add the path to the current screen where the ome.companion will be saved
// IMPORTANT: the path HAS TO be a direct parent of the image.
// It is recommended to use the path corresponding to the current screen.
screenOutputFolder.put(screenName, pathToScreenExperiment.getAbsolutePath())

// generate the companion.ome file
PlateGenerator.createCompanionFileFromImages(screenHierarchy, screenOutputFolder, WellPlateLayout.WELL_PLATE_96);
println "Companion file saved in "+pathToScreenExperiment.getAbsolutePath()


/*
 * imports
 */
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import ch.epfl.biop.hcs.companion.PlateGenerator
import ch.epfl.biop.hcs.companion.WellPlateLayout
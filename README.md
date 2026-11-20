# OMERO tools

This repository groups useful tools for everyday OMERO usage.

# Download images from OMERO

## Description
> Plugins > OMERO > **Download from OMERO**

This plugin downloads the specified images in a local destination. If another object is specified by the user (i.e. dataset, project, etc),
all the images contained within this object are downloaded. A proper folder hierarchy, based on the
image hierarchy on OMERO, is also created locally.

> The OMERO credentials will be asked automatically after the first start of the plugin.
> Once connected to OMERO, the credentials will not be asked again until you close Fiji

---

## Inputs

### SciJava Parameters
| Parameter        | Description                                                      |
|------------------|------------------------------------------------------------------|
| `Host`           | OMERO server address                                             |
| `Port`           | OMERO port (default 4064)                                        |
| `Object(s) URL`  | A valid OMERO URL of image(s), dataset(s) or project(s) |
| `Save directory` | Local folder used to save the images             |

---

## Outputs

| Output         | Description                                                       |
|----------------|-------------------------------------------------------------------|
| **Images**     | Raw image files of all OMERO images encapsulated in the given URL |


# Open OMERO images to Fiji

## Description
> Plugins > OMERO > **Import to Fiji**

This plugin imports the specified images into Fiji, and opens them as an ImagePlus object. If another object is specified by the user (i.e. dataset, project, etc),
all the images contained within this object are imported. 

> The OMERO credentials will be asked automatically after the first start of the plugin.
> Once connected to OMERO, the credentials will not be asked again until you close Fiji

---

## Inputs

### SciJava Parameters
| Parameter       | Description                                                                                      |
|-----------------|--------------------------------------------------------------------------------------------------|
| `Host`          | OMERO server address                                                                             |
| `Port`          | OMERO port (default 4064)                                                                        |
| `Object(s) URL` | A valid OMERO URL of image(s), dataset(s) or project(s) |

---

## Outputs

| Output         | Description                                                         |
|----------------|---------------------------------------------------------------------|
| **Images**     | ImagePlus objects of all OMERO images encapsulated in the given URL |


# Plate companion generator

## Description
> Plugins > OMERO > **Plate Companion Generator**

This plugin creates a companion.ome file, containing the plate/run/well/image layout compatible with OMERO.
This file can be uploaded on OMERO as a standard screen, using OMERO.insight.

> INFO: this plugin allows to create only one companion file at a time i.e. one screen at a time, 
> with multiple plates and multiple plate acquisitions per plate
> 
> It's also possible to generate the companion.ome file using a script calling the API
> instead of using the UI. Please have a look to the [example scripts]()
---

## Inputs

### companion.ome parameters
| Parameter             | Description                           |
|-----------------------|---------------------------------------|
| `Companion file name` | Name of the file                      |
| `Saving path`         | Directory where to save the companion |

> WARNING: all the images HAVE TO be saved under the `Saving path` directory 
> or under any subfolder(s) within the `Saving path` directory

### Plate parameters

By default, the first plate is already selected.
- `right click` on the plate name -> `Rename` -> give a new name to the plate and click `ok`
- `+ New plate`: Adds a new plate to the screen

### Plate Acquisition (Run) parameters

By default, the first run is already selected.
- `right click` on the run name -> `Rename` -> give a new name to the run and click `ok`
- `+ New run`: Adds a new plate acquisition (run) to the plate

Choose an option to add images into the right wells
- `From folder`: All the images per plate acquisition are stored in a separate folder, with a formatted name including, at least, the  well position (i.e. row and column).
  - `Directory` : give the path to directory where **all and only images** linked to the current Plate/Run are located.
  This directory should not contain any other files.
  - `Regex for well parsing`: the java compliant regex string with two groups: *row* for the well row and *column* for the well column. 
  The *row* group must be a letter, not case-sensitive ; the *column* group must be a number.
  > Image name example: `20260906_test_well_A10_plate1-run2.tif`
  > 
  > Regex:  
- `Manual selection`: manually select which image(s) go(es) into which well
  - Click on the corresponding well and choose one or more images
---

## Outputs

| Output                     | Description                                                                                                         |
|----------------------------|---------------------------------------------------------------------------------------------------------------------|
| **xxx.companion.ome file** | The companion.ome file containing the screen/plates description that can be uploaded, as is, to OMERO, as a screen. |


## Limitations

- RGB single files cannot be stacking in multiples channels
- Cannot mix RGB files with monochrome files in the same companion.ome
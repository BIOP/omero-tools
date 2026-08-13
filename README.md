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

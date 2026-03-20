PublicationDelivery
  PublicationTimestamp
  ParticipantRef
  dataObjects
    CompositeFrame
      keyList
        KeyValue
          Key
          Value
      TypeOfFrameRef
      codespaces
        Codespace
          Xmlns
          XmlnsUrl
          Description
      frames
        SiteFrame
          keyList **
          TypeOfFrameRef **
          stopPlaces
            StopPlace
              keyList **
              Name
              PrivateCode
              placeTypes
                TypeOfPlaceRef
              Url
              PostalAddress
                Street
                Town
                PostCode
                Province
              AccessibilityAssessment
                MobilityImpairedAccess
                limitations
                  AccessibilityLimitation
                    WheelchairAccess
                    StepFreeAccess
                    StairFreeAccess
                    EscalatorFreeAccess
                    LiftFreeAccess
                    RampFreeAccess
                    LevelAccessIntoVehicle
                    AudibleSignalsAvailable
                    VisualSignsAvailable
                    TactileGuidanceAvailable
                    GuideDogAccess
              PublicUse
              Gated
              Lighting
              TopographicPlaceRef
              SiteType
              Locale
                TimeZone
                DefaultLanguage
              ParentSiteRef
              levels
                Level
                  keyList **
                  Name **
                  ShortName
                  PublicUse **
                  RelativeLevelOrder
              entrances
                Entrance
                  keyList **
                  Name **
                  PublicUse **
                  Gated **
                  SiteRef
                  equipmentPlaces
                    EquipmentPlace
                      keyList **
                      Centroid
                        Location
                          Longitude
                          Latitude
                      PublicUse **
                      placeEquipments
                        AccessVehicleEquipmentRef
                        StaircaseEquipmentRef
                        AccessVehicleEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          Fixed
                          Hoist
                          Ramp
                          BearingCapacity
                          SuitableFor
                          AssistedBoardingLocation
                          GuideDogsAllowed
                        LiftEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          infoLinks
                            InfoLink
                          Width
                          Height
                          DirectionOfUse
                          SafeForGuideDog
                          Depth
                          MaximumLoad
                          WheelchairPassable
                          WheelchairTurningCircle
                          InternalWidth
                          InternalHeight
                          ThroughLoader
                          Attendant
                          AlarmButton
                        LiftEquipmentRef
                        RampEquipmentRef
                        StaircaseEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          SafeForGuideDog **
                          NumberOfSteps
                          StepColourContrast
                          StepCondition
                          TactileWriting
                          TopEnd
                          BottomEnd
                        EntranceEquipmentRef
                        SanitaryEquipmentRef
                        EscalatorEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          Height **
                          SafeForGuideDog **
                          HandrailType
                          TactileWriting **
                          TopEnd **
                          BottomEnd **
                          DogsMustBeCarried
                        PassengerInformationEquipmentRef
                        TravelatorEquipmentRef
                        RampEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          Width **
                          Height **
                          SafeForGuideDog **
                          Length
                          TactileWriting **
                        PassengerInformationEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          Fixed **
                          PassengerInformationEquipmentList
                          TypeOfPassengerInformationEquipmentRef
                        EntranceEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          Door
                          RevolvingDoor
                        EscalatorEquipmentRef
                        TravelatorEquipment
                          keyList **
                          Name **
                          PrivateCode **
                          OutOfService
                          SafeForGuideDog **
                          Length **
                          IntegratesAnEscalatorPart
                  IsExternal
                  IsEntry
                  IsExit
              placeEquipments **
              localServices
                AssistanceService
                  validityConditions
                    AvailabilityCondition
                      dayTypes
                        DayType
                          Name **
                          properties
                            PropertyOfDay
                              DaysOfWeek
                              HolidayTypes
                          timebands
                            Timeband
                              StartTime
                              EndTime
                  keyList **
                  Name **
                  infoLinks **
                  AssistanceFacilityList
                  AssistanceAvailability
                  Staffing
                  Languages
                  AccessibilityTrainedStaff
              TransportMode
              StopPlaceType
              unlocalisedEquipments
                SanitaryEquipment
                  keyList **
                  Name **
                  Description **
                  SanitaryFacilityList
              quays
                Quay
                  keyList **
                  placeTypes **
                  Name **
                  PrivateCode **
                  AccessibilityAssessment **
                  PublicUse **
                  Covered
                  Gated **
                  Lighting **
                  SiteRef **
                  LevelRef
                  equipmentPlaces **
                  TransportMode **
                  BoardingUse
                  AlightingUse
                  Length **
                  Width **
                  PlateCode
                  QuayType
                  PlatformHeight
                  ParentQuayRef
              accessSpaces
                AccessSpace
                  keyList **
                  Name **
                  PrivateCode **
                  AccessibilityAssessment **
                  PublicUse **
                  Covered **
                  Gated **
                  Lighting **
                  SiteRef **
                  equipmentPlaces **
                  AccessSpaceType
                  PassageType
                  ParentAccessSpaceRef
              pathLinks
                SitePathLink
                  keyList **
                  Name **
                  From
                  To
                  PublicUse **
                  AllowedUse
                  SiteRef **
                  placeEquipments **
        ResourceFrame
          keyList **
          TypeOfFrameRef **
          responsibilitySets
            ResponsibilitySet
              keyList **
              Name **
              roles
                ResponsibilityRoleAssignment
                  ResponsibilitySetRef
                  Description **
                  DataRoleType
                  StakeholderRoleType
                  ResponsibleOrganisationRef
                  ResponsiblePartRef
                    type
          typesOfValue
            ValueSet
              Name **
              values
                TypeOfPlace
                  Name **
                TypeOfPassengerInformationEquipment
                  Name **
          organisations
            Operator
              keyList **
              VATNumber
              Name **
              ShortName **
              ContactDetails
                Email
                FurtherDetails
              OrganisationType
